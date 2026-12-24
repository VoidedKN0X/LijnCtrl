package com.vknxworks.lijnctrl.data.auth

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM with keys that live in the phone's secure hardware (Android Keystore) and can't be read out.
 *
 * Every text says which key it was made with ("k2:<key>:..."); one without that is from before 0.31.2 and belongs to
 * [OLD_ALIAS], maybe in the phone's separate security chip (StrongBox), where keys can stop working after a phone
 * update. New keys are never made there. Reading never makes a key, and a new key never takes another's place.
 */
object KeystoreCrypto {
    private const val OLD_ALIAS = "lijnctrl_credentials"
    private const val NEW_ALIAS = "lijnctrl_credentials_"
    private const val PROVIDER = "AndroidKeyStore"
    private const val TRANSFORM = "AES/GCM/NoPadding"
    private const val PREFIX = "k2:"

    @Volatile private var current: String? = null

    private fun store() = KeyStore.getInstance(PROVIDER).apply { load(null) }

    private fun make(): String {
        val alias = NEW_ALIAS + ByteArray(6).also(SecureRandom()::nextBytes).joinToString("") { "%02x".format(it) }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        gen.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        gen.generateKey()
        return alias
    }

    /** Throws when it can't be done. What comes out was opened again first. */
    @Synchronized
    fun encrypt(plain: String): String {
        val known = current?.let(::listOf)
            ?: runCatching { store().aliases().toList().filter { it.startsWith(NEW_ALIAS) } }.getOrDefault(emptyList())
        for (alias in known) runCatching { return encryptWith(alias, plain) }
        val new = make()
        // A key that can't be used (right now) isn't kept: nothing was encrypted with it.
        return runCatching { encryptWith(new, plain) }.onFailure { runCatching { store().deleteEntry(new) } }.getOrThrow()
    }

    private fun encryptWith(alias: String, plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORM)
        cipher.init(Cipher.ENCRYPT_MODE, store().getKey(alias, null) as SecretKey)
        val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val text = PREFIX + alias.removePrefix(NEW_ALIAS) + ":" + Base64.encodeToString(cipher.iv + ct, Base64.NO_WRAP)
        check(open(text) == plain) { "read back something else" }
        current = alias
        return text
    }

    /** From an earlier version, maybe with a key in the security chip. */
    fun isOld(encoded: String): Boolean = !encoded.startsWith(PREFIX)

    /** Null when it can't be opened, now or any more. */
    fun decrypt(encoded: String): String? = runCatching { open(encoded) }.getOrNull()

    private fun open(encoded: String): String {
        val alias = if (isOld(encoded)) OLD_ALIAS else NEW_ALIAS + encoded.removePrefix(PREFIX).substringBefore(':')
        val data = Base64.decode(encoded.substringAfterLast(':'), Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORM)
        cipher.init(Cipher.DECRYPT_MODE, store().getKey(alias, null) as SecretKey, GCMParameterSpec(128, data, 0, 12))
        return String(cipher.doFinal(data, 12, data.size - 12), Charsets.UTF_8)
    }
}
