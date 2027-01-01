package com.vknxworks.lijnctrl.data.auth

import java.io.IOException
import android.content.Context
import com.vknxworks.lijnctrl.data.lock.LockVault
import com.vknxworks.lijnctrl.data.lock.SealNow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The De Lijn API key. On the phone it's always encrypted: with a Keystore key that never leaves the phone's
 * secure hardware, and, while the app lock is on, with the app PIN as well (sealed in [LockVault]). The
 * readable key only lives in memory while the app is unlocked, and is dropped the moment it locks.
 *
 * A saved key that can't be opened stays as it is until you save another one: it is tried again a few times, and at
 * every start.
 */
class ApiKeyStore(
    context: Context,
    private val vault: LockVault,
    /** Whether a key that is written now is sealed with the PIN. Asked only under [loadLock]. */
    private val sealNow: SealNow,
    scope: CoroutineScope,
    name: String = "api_key",
    /** Another key was saved, or this one removed. */
    private val onChanged: () -> Unit = {},
) {
    private val prefs = context.applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE)

    private val _hasKey = MutableStateFlow(prefs.contains(K_STORED))

    /** A key is saved (it may be unreadable right now, while the app is locked). */
    val hasKey: StateFlow<Boolean> = _hasKey.asStateFlow()

    private val _key = MutableStateFlow<String?>(null)

    /** The readable key, or null when there's none or the app is locked. */
    val key: StateFlow<String?> = _key.asStateFlow()

    private val _loaded = MutableStateFlow(false)

    /**
     * The saved key has been read (or there's none, or it's sealed until the app is unlocked). Until then [key]
     * is still null and says nothing about whether the key can be read.
     */
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    /** Held from asking [sealNow] until the key is written: turning the lock off can't come in between. */
    private val loadLock = Any()

    init {
        // Without the app lock the key can be read straight away; with it, only after the first unlock. Reading
        // it asks the phone's secure hardware (slow, StrongBox especially), so that happens off the main thread.
        val s = stored()
        if (s == null || LockVault.isSealed(s)) _loaded.value = true
        else scope.launch(Dispatchers.Default) {
            // Often it only took a moment: nothing is said yet.
            if (KeystoreCrypto.decrypt(s.removePrefix(KS_PREFIX)) == null) delay(300)
            ensureLoaded()
            for (pause in listOf(1_000L, 4_000L, 15_000L, 60_000L, 300_000L)) {
                if (!retry()) break
                delay(pause)
            }
        }
    }

    /** Tries once more to read a key that couldn't be opened. True when it still can't. */
    private fun retry(): Boolean = synchronized(loadLock) {
        val s = stored()
        if (_key.value != null || s == null || LockVault.isSealed(s)) return false
        read(s)
        _key.value == null
    }

    /** Opens [s] (not sealed with the PIN), and saves it with a new key when it is from an earlier version. */
    private fun read(s: String) {
        val sealed = s.removePrefix(KS_PREFIX)
        val plain = KeystoreCrypto.decrypt(sealed) ?: return
        _key.value = plain
        if (KeystoreCrypto.isOld(sealed)) runCatching { KeystoreCrypto.encrypt(plain) }.onSuccess { write(KS_PREFIX + it) }
    }

    /**
     * Reads the saved key now if the background read hasn't finished yet (it waits for it when it's running).
     * Everything that reads or changes the key outside the UI's own state goes through here first.
     */
    private fun ensureLoaded() {
        synchronized(loadLock) {
            if (_loaded.value) return
            stored()?.let { if (!LockVault.isSealed(it)) read(it) }
            _loaded.value = true
        }
    }

    /** The readable key right now, waiting for the saved key to be read first. May block briefly: not for composition. */
    fun current(): String? {
        ensureLoaded()
        return _key.value
    }

    private fun stored(): String? = prefs.getString(K_STORED, null)

    /** On the disk when this returns. False: what was saved before is still there. */
    private fun write(value: String?): Boolean {
        val before = stored()
        fun put(v: String?) = prefs.edit().apply { if (v == null) remove(K_STORED) else putString(K_STORED, v) }
        val ok = put(value).commit()
        // Android keeps the new value in memory also when it couldn't be saved.
        if (!ok) put(before).apply()
        _hasKey.value = (if (ok) value else before) != null
        return ok
    }

    /** Saves a new key: sealed with the PIN when the app lock is on, otherwise with the Keystore only. False: nothing changed. */
    fun set(key: String): Boolean = setAll(listOf(this to key.trim()))

    /** False: the key couldn't be removed, and is still there. */
    fun clear(): Boolean {
        synchronized(loadLock) {
            ensureLoaded()
            if (!write(null)) return false
            _key.value = null
        }
        onChanged()
        return true
    }

    /** The app lock was just turned on: seal the key with the PIN from now on. */
    fun seal(): Unit = synchronized(loadLock) {
        ensureLoaded()
        val plain = _key.value ?: return
        if (sealNow()) vault.seal(plain)?.let(::write)
    }

    /**
     * The app lock is being turned off (the vault is still open): back to Keystore-only encryption. Throws when that isn't
     * on the disk: without the lock the sealed key would be lost.
     */
    fun unseal(): Unit = synchronized(loadLock) {
        ensureLoaded()
        val s = stored() ?: return
        // Not sealed with the lock: nothing of it goes.
        if (!LockVault.isSealed(s)) return
        // Sealed with an earlier lock whose key is gone: no use with or without this one.
        val plain = vault.open(s) ?: if (vault.isOpen) return else throw IOException("locked")
        if (!write(KS_PREFIX + KeystoreCrypto.encrypt(plain))) throw IOException("not saved")
        _key.value = plain
    }

    /** Locked: the readable key leaves memory. */
    fun onLocked(): Unit = synchronized(loadLock) {
        ensureLoaded()
        if (vault.enabled) _key.value = null
    }

    /** Unlocked: read the key again, and seal it if it somehow isn't sealed yet. */
    fun onUnlocked(): Unit = synchronized(loadLock) {
        ensureLoaded()
        val s = stored() ?: return
        if (LockVault.isSealed(s)) {
            _key.value = vault.open(s)
        } else {
            val plain = KeystoreCrypto.decrypt(s.removePrefix(KS_PREFIX))
            _key.value = plain
            if (plain != null && sealNow()) vault.seal(plain)?.let(::write)
        }
    }

    companion object {
        private const val K_STORED = "stored"
        private const val KS_PREFIX = "ks1:"

        /**
         * Saves several keys as one: all of them are encrypted before the first is written, and when one can't be
         * written the others get back what they had. False: nothing changed.
         */
        fun setAll(keys: List<Pair<ApiKeyStore, String>>): Boolean {
            if (!held(keys.map { it.first }) { writeAll(keys) }) return false
            for ((store, _) in keys) store.onChanged()
            return true
        }

        /** Runs [then] with every one of [stores] held, in the order given. */
        private fun held(stores: List<ApiKeyStore>, then: () -> Boolean): Boolean =
            if (stores.isEmpty()) then() else synchronized(stores.first().loadLock) { held(stores.drop(1), then) }

        private fun writeAll(keys: List<Pair<ApiKeyStore, String>>): Boolean {
            val ready = keys.map { (store, key) ->
                store.ensureLoaded()
                // With the lock on, only sealed with the PIN: not when the app was locked meanwhile.
                val sealed = if (store.sealNow()) store.vault.seal(key) else runCatching { KS_PREFIX + KeystoreCrypto.encrypt(key) }.getOrNull()
                Triple(store, key, sealed ?: return false)
            }
            val before = mutableListOf<Pair<ApiKeyStore, String?>>()
            for ((store, _, sealed) in ready) {
                before += store to store.stored()
                if (!store.prefs.edit().putString(K_STORED, sealed).commit()) {
                    before.forEach { (s, old) -> s.write(old) }
                    return false
                }
            }
            for ((store, key, _) in ready) {
                store._hasKey.value = true
                store._key.value = key
                // Locked while this was being saved: the readable key doesn't stay in memory.
                if (store.vault.enabled && !store.vault.isOpen) store._key.value = null
            }
            return true
        }
    }
}
