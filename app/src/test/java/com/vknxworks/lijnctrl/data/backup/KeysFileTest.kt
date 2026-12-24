package com.vknxworks.lijnctrl.data.backup

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.math.BigInteger

/** The file with the API keys. All keys here are made up. The same tests as LijnCtrl-Linux's src/data/keysfile.rs. */
class KeysFileTest {
    private val password = "correct horse"
    private val api = "0123456789abcdef0123456789abcdef"
    private val gtfs = "fedcba9876543210fedcba9876543210"
    private val text by lazy { KeysFile.seal(ApiKeys(api, gtfs), password) }

    private fun problem(block: () -> Unit): KeysProblem = assertThrows(KeysFileException::class.java) { block() }.problem
    private fun parsing(text: String) = problem { KeysFile.parse(text) }

    /** [text] with one value changed; "kdf.x" for one inside. */
    private fun with(name: String, value: JsonElement): String {
        val o = Json.parseToJsonElement(text).jsonObject
        val changed = if (name.startsWith("kdf.")) o + ("kdf" to JsonObject(o["kdf"]!!.jsonObject + (name.removePrefix("kdf.") to value))) else o + (name to value)
        return JsonObject(changed).toString()
    }

    private fun value(from: String, name: String): JsonElement {
        val o = Json.parseToJsonElement(from).jsonObject
        return if (name.startsWith("kdf.")) o["kdf"]!!.jsonObject[name.removePrefix("kdf.")]!! else o[name]!!
    }

    @Test
    fun roundTripAndAWrongPassword() {
        assertFalse(api in text)
        val file = KeysFile.parse(text)
        val keys = KeysFile.open(file, password)
        assertEquals(api, keys.api)
        assertEquals(gtfs, keys.gtfs)
        assertEquals("ApiKeys", keys.toString())
        assertEquals(KeysProblem.WRONG_PASSWORD, problem { KeysFile.open(file, "correct horsf") })
        // The settings import refuses it, also the one in earlier versions (it looks at `app`).
        assertFalse(assertThrows(ExportFormatException::class.java) { SettingsFile.parse(text) }.newer)
    }

    @Test
    fun oneKeyOnly() {
        KeysFile.open(KeysFile.parse(KeysFile.seal(ApiKeys(api, null), password)), password).let {
            assertEquals(api, it.api)
            assertNull(it.gtfs)
        }
        KeysFile.open(KeysFile.parse(KeysFile.seal(ApiKeys(null, gtfs), password)), password).let {
            assertNull(it.api)
            assertEquals(gtfs, it.gtfs)
        }
        assertThrows(IllegalArgumentException::class.java) { KeysFile.seal(ApiKeys(null, null), password) }
    }

    @Test
    fun passwords() {
        assertEquals(KeysFile.PasswordProblem.TOO_SHORT, KeysFile.passwordProblem("1234567", "1234567"))
        assertEquals(KeysFile.PasswordProblem.MISMATCH, KeysFile.passwordProblem("12345678", "12345679"))
        assertEquals(KeysFile.PasswordProblem.TOO_SHORT, KeysFile.passwordProblem("🚋🚋🚋🚋", "🚋🚋🚋🚋"))
        assertNull(KeysFile.passwordProblem("e\u0301t\u00e9 🚋 12", "\u00e9te\u0301 🚋 12"))
        val file = KeysFile.parse(KeysFile.seal(ApiKeys(api, null), "\u00e9t\u00e9 à Gand 🚋"))
        assertEquals(api, KeysFile.open(file, "e\u0301te\u0301 a\u0300 Gand 🚋").api)
        assertEquals(KeysProblem.WRONG_PASSWORD, problem { KeysFile.open(file, "ete a Gand 🚋") })
    }

    @Test
    fun damagedAndCutOff() {
        // Anything cut off is refused before the password is asked, and says so once the file says what it is.
        for (n in 0 until text.trimEnd().length step 7) {
            val expected = if ("\"LijnCtrl-keys\"" in text.take(n)) KeysProblem.DAMAGED else KeysProblem.NOT_KEYS_FILE
            assertEquals(expected, parsing(text.take(n)))
        }
        val other = KeysFile.seal(ApiKeys(api, gtfs), password)
        for (name in listOf("data", "nonce", "kdf.salt", "check")) {
            assertEquals(name, KeysProblem.DAMAGED, parsing(with(name, value(other, name))))
            assertEquals(name, KeysProblem.DAMAGED, parsing(with(name, JsonPrimitive(""))))
            assertEquals(name, KeysProblem.DAMAGED, parsing(with(name, JsonNull)))
            assertEquals(name, KeysProblem.DAMAGED, parsing(with(name, JsonPrimitive("%%%"))))
        }
        assertEquals(KeysProblem.DAMAGED, parsing(with("cipher", JsonPrimitive("none"))))
        assertEquals(KeysProblem.DAMAGED, parsing("""{"app":"LijnCtrl-keys"}"""))
    }

    @Test
    fun newerAndForeignFiles() {
        assertEquals(KeysProblem.TOO_NEW, parsing(with("format", JsonPrimitive(2))))
        assertEquals(KeysProblem.TOO_NEW, parsing("""{"app":"LijnCtrl-keys","format":99999999999999999999,"kdf":"new"}"""))
        for (t in listOf("""{"app":"LijnCtrl","format":1}""", "[1]", "", "null", "[".repeat(16_000))) assertEquals(KeysProblem.NOT_KEYS_FILE, parsing(t))
        assertEquals(KeysProblem.DAMAGED, parsing("""{"app":"LijnCtrl-keys","x":""" + "[".repeat(16_000)))
    }

    @Test
    fun aFileThatWouldKeepThePhoneBusyIsRefused() {
        val asked = listOf(JsonPrimitive(0), JsonPrimitive(1000), JsonPrimitive(599_999), JsonPrimitive(2_000_001), JsonPrimitive(4_294_967_296L), JsonPrimitive(-1), JsonPrimitive(BigInteger.TEN.pow(300)), JsonPrimitive("600000"))
        text
        for (n in asked) {
            val start = System.nanoTime()
            assertEquals("$n", KeysProblem.DAMAGED, parsing(with("kdf.iterations", n)))
            assertTrue((System.nanoTime() - start) / 1_000_000 < 500)
        }
    }

    /** Made by LijnCtrl for Android and for Linux: both apps have the same two files. */
    @Test
    fun filesFromBothApps() {
        for (name in listOf("keys-android.json", "keys-linux.json")) {
            val file = KeysFile.parse(javaClass.classLoader!!.getResource(name)!!.readText())
            val keys = KeysFile.open(file, "\u00e9t\u00e9 à Gand 🚋 2026")
            assertEquals(name, api, keys.api)
            assertEquals(name, gtfs, keys.gtfs)
            assertEquals(name, KeysProblem.WRONG_PASSWORD, problem { KeysFile.open(file, "wrong password") })
        }
    }

    /** Makes the Android file of [filesFromBothApps] when KEYSFILE_OUT says where to. */
    @Test
    fun makeTheAndroidFile() {
        val out = System.getenv("KEYSFILE_OUT") ?: return
        File(out).writeText(KeysFile.seal(ApiKeys(api, gtfs), "\u00e9t\u00e9 à Gand 🚋 2026"))
    }
}
