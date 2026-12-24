package com.vknxworks.lijnctrl.data.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.Normalizer
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** The keys in a keys file. Never printed: [toString] doesn't show them. */
class ApiKeys(val api: String?, val gtfs: String?) {
    val isEmpty: Boolean get() = api == null && gtfs == null
    override fun toString() = "ApiKeys"
}

enum class KeysProblem { NOT_KEYS_FILE, TOO_NEW, DAMAGED, WRONG_PASSWORD }

class KeysFileException(val problem: KeysProblem) : Exception(problem.name)

/**
 * The De Lijn API key and the GTFS Realtime key in a file for another device, always encrypted with a password. The
 * same file on Android and Linux (LijnCtrl-Linux: src/data/keysfile.rs).
 *
 * A small JSON object: `app` ("LijnCtrl-keys", so LijnCtrl's settings import never takes it for a settings file),
 * `format`, `kdf` (`name`, `iterations`, `salt`), `cipher`, `nonce`, `data` and `check`; bytes are Base64. `data` is
 * `{"apiKey":…,"gtfsKey":…}` sealed with AES-256-GCM, with everything before it ([header]) as additional data. The key
 * comes from the password (Unicode NFC, UTF-8) with PBKDF2-HMAC-SHA256. `check` is the SHA-256 of the header and the
 * data as they stand in the file: it says nothing about the keys or the password, and tells a damaged file from a
 * wrong password.
 */
object KeysFile {
    const val APP = "LijnCtrl-keys"
    const val FORMAT = 1
    const val MIN_PASSWORD = 8

    /** Biggest file read: a keys file is well under a kilobyte. */
    const val MAX_BYTES = 16 * 1024

    private const val KDF = "PBKDF2-HMAC-SHA256"
    private const val CIPHER = "AES-256-GCM"
    private const val ITERATIONS = 600_000

    /** More would keep the phone busy for a long time: a file that asks for it isn't from LijnCtrl. */
    private const val MAX_ITERATIONS = 2_000_000
    private const val SALT = 16
    private const val NONCE = 12
    private const val TAG = 16
    private const val MAX_KEY = 512

    @Serializable
    private class Content(val apiKey: String? = null, val gtfsKey: String? = null)

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
    private val pretty = Json { prettyPrint = true }

    /** A file that was read and looks whole; [open] needs the password. */
    class Sealed internal constructor(
        internal val iterations: Int,
        internal val salt: ByteArray,
        internal val nonce: ByteArray,
        internal val data: ByteArray,
        internal val header: ByteArray,
    )

    enum class PasswordProblem { TOO_SHORT, MISMATCH }

    /** Null when [password] and its [repeat] can be used; otherwise what's wrong. Counted in characters, as on Linux. */
    fun passwordProblem(password: String, repeat: String): PasswordProblem? {
        val p = normal(password)
        return when {
            p.codePointCount(0, p.length) < MIN_PASSWORD -> PasswordProblem.TOO_SHORT
            p != normal(repeat) -> PasswordProblem.MISMATCH
            else -> null
        }
    }

    /** The file with [keys]. Slow on purpose (the password), so off the main thread. It was opened again before it's returned. */
    fun seal(keys: ApiKeys, password: String): String {
        require(!keys.isEmpty && passwordProblem(password, password) == null)
        val random = SecureRandom()
        val salt = ByteArray(SALT).also(random::nextBytes)
        val nonce = ByteArray(NONCE).also(random::nextBytes)
        val header = header(ITERATIONS, salt, nonce)
        val key = derive(password, salt, ITERATIONS)
        val plain = json.encodeToString(Content.serializer(), Content(keys.api, keys.gtfs)).toByteArray(Charsets.UTF_8)
        val data = crypt(Cipher.ENCRYPT_MODE, key, nonce, header, plain)
        val text = pretty.encodeToString(
            JsonObject.serializer(),
            buildJsonObject {
                put("app", APP)
                put("format", FORMAT)
                put("kdf", buildJsonObject { put("name", KDF); put("iterations", ITERATIONS); put("salt", b64(salt)) })
                put("cipher", CIPHER)
                put("nonce", b64(nonce))
                put("data", b64(data))
                put("check", check(header, data))
            },
        ) + "\n"
        val back = open(parse(text), key)
        check(back.api == keys.api && back.gtfs == keys.gtfs) { "read back something else" }
        return text
    }

    /** Looks at the file without its password. Throws [KeysFileException]. */
    fun parse(text: String): Sealed {
        val o = try {
            json.parseToJsonElement(text).jsonObject
        } catch (e: Throwable) {
            // (Also a stack overflow: thousands of brackets inside each other.)
            if (e !is Exception && e !is StackOverflowError) throw e
            // Cut off or damaged, it is no JSON any more, but it may still say what it was.
            throw KeysFileException(if (text.trimStart().startsWith("{") && "\"$APP\"" in text) KeysProblem.DAMAGED else KeysProblem.NOT_KEYS_FILE)
        }
        if (o.text("app") != APP) throw KeysFileException(KeysProblem.NOT_KEYS_FILE)
        val format = o.number("format") ?: throw KeysFileException(KeysProblem.DAMAGED)
        if (format > FORMAT) throw KeysFileException(KeysProblem.TOO_NEW)
        val kdf = o["kdf"] as? JsonObject
        val iterations = kdf?.number("iterations")?.takeIf { it in ITERATIONS..MAX_ITERATIONS }
        val salt = kdf?.bytes("salt")?.takeIf { it.size == SALT }
        val nonce = o.bytes("nonce")?.takeIf { it.size == NONCE }
        val data = o.bytes("data")?.takeIf { it.size > TAG }
        if (format != FORMAT || kdf?.text("name") != KDF || o.text("cipher") != CIPHER || iterations == null || salt == null || nonce == null || data == null) {
            throw KeysFileException(KeysProblem.DAMAGED)
        }
        val header = header(iterations, salt, nonce)
        if (o.text("check") != check(header, data)) throw KeysFileException(KeysProblem.DAMAGED)
        return Sealed(iterations, salt, nonce, data, header)
    }

    /** The keys in [file]. Slow on purpose, so off the main thread. Throws [KeysFileException]. */
    fun open(file: Sealed, password: String): ApiKeys = open(file, derive(password, file.salt, file.iterations))

    private fun open(file: Sealed, key: SecretKeySpec): ApiKeys {
        val plain = try {
            crypt(Cipher.DECRYPT_MODE, key, file.nonce, file.header, file.data)
        } catch (e: AEADBadTagException) {
            throw KeysFileException(KeysProblem.WRONG_PASSWORD)
        }
        val content = try {
            json.decodeFromString(Content.serializer(), String(plain, Charsets.UTF_8))
        } catch (e: Exception) {
            // Without the cause: it could quote what was in the file.
            throw KeysFileException(KeysProblem.DAMAGED)
        }
        val keys = ApiKeys(content.apiKey, content.gtfsKey)
        if (keys.isEmpty || !usable(keys.api) || !usable(keys.gtfs)) throw KeysFileException(KeysProblem.DAMAGED)
        return keys
    }

    /** Keys are sent in a request's header: visible ASCII, nothing else. */
    private fun usable(key: String?) = key == null || (key.length in 1..MAX_KEY && key.all { it in '!'..'~' })

    private fun header(iterations: Int, salt: ByteArray, nonce: ByteArray): ByteArray =
        listOf(APP, "$FORMAT", KDF, "$iterations", b64(salt), CIPHER, b64(nonce)).joinToString("\n").toByteArray(Charsets.US_ASCII)

    private fun check(header: ByteArray, data: ByteArray): String =
        b64(MessageDigest.getInstance("SHA-256").apply { update(header); update('\n'.code.toByte()) }.digest(b64(data).toByteArray(Charsets.US_ASCII)))

    private fun crypt(mode: Int, key: SecretKeySpec, nonce: ByteArray, header: ByteArray, bytes: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(mode, key, GCMParameterSpec(TAG * 8, nonce))
        cipher.updateAAD(header)
        return cipher.doFinal(bytes)
    }

    private fun derive(password: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(normal(password).toCharArray(), salt, iterations, 256)
        return try {
            SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    /** One keyboard writes é as one character, another as e and an accent: the same password on both. */
    private fun normal(password: String): String = Normalizer.normalize(password, Normalizer.Form.NFC)

    private fun JsonObject.text(name: String): String? = (this[name] as? JsonPrimitive)?.takeIf { it.isString }?.content
    private fun JsonObject.number(name: String): Int? = (this[name] as? JsonPrimitive)?.takeIf { !it.isString }?.let { it.intOrNull ?: if (it.content.toBigIntegerOrNull() != null) Int.MAX_VALUE else null }
    private fun JsonObject.bytes(name: String): ByteArray? = text(name)?.let { runCatching { Base64.getDecoder().decode(it) }.getOrNull() }
    private fun b64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
}
