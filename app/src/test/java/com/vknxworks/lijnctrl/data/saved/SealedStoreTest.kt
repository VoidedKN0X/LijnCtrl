package com.vknxworks.lijnctrl.data.saved

import com.vknxworks.lijnctrl.data.crypto.DataKeyStore
import com.vknxworks.lijnctrl.data.crypto.KeyWrapper
import com.vknxworks.lijnctrl.data.crypto.SealedFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** The saved data's move from the settings store into the encrypted file, and what happens when the key is gone. */
class SealedStoreTest {
    private fun tempDir(): File = Files.createTempDirectory("lijnctrl-store").toFile()

    /** Stands in for the Android Keystore: a wrap only its own [secret] can undo. */
    private class FakeWrapper(var secret: Byte = 7, var broken: Boolean = false) : KeyWrapper {
        /** [broken] only means: no answer right now. */
        var busy = false
        override fun isBusy(error: Throwable) = busy

        override fun wrap(plain: ByteArray): ByteArray {
            if (broken) throw IllegalStateException("keystore unavailable")
            return byteArrayOf(secret) + plain.map { (it + secret).toByte() }
        }

        override fun unwrap(wrapped: ByteArray): ByteArray {
            if (broken) throw IllegalStateException("keystore unavailable")
            if (wrapped[0] != secret) throw IllegalStateException("wrong key")
            return wrapped.drop(1).map { (it - secret).toByte() }.toByteArray()
        }
    }

    /** Stands in for the settings store: one string, or nothing. */
    private class FakeOld(var value: String? = null, var complete: Boolean = true, var failClear: Boolean = false) : OldHome<String> {
        var clears = 0
        override suspend fun read() = OldHome.Found(value ?: "", value != null, complete)
        override suspend fun clear() {
            if (failClear) throw IllegalStateException("can't write the settings")
            clears++
            value = null
        }
    }

    private val scope = CoroutineScope(Dispatchers.Default)

    private fun store(dir: File, old: FakeOld, wrapper: KeyWrapper = FakeWrapper()) = SealedStore(
        dir, "saved.json", DataKeyStore(dir, wrapper), old, "",
        encode = { it.toByteArray(Charsets.UTF_8) },
        decode = { bytes -> String(bytes, Charsets.UTF_8).also { if (it.startsWith("!")) throw IllegalArgumentException("damaged") } },
        scope = scope,
        merge = { now, older -> listOf(now, older).filter { it.isNotEmpty() }.joinToString("+") },
        retries = emptyList(),
    )

    @Test
    fun oldValuesMoveIntoASealedFileAndAreRemovedAfterwards() = runBlocking {
        val dir = tempDir()
        val old = FakeOld("stops")
        val s = store(dir, old)
        s.awaitReady()
        assertEquals("stops", s.data.value)
        assertFalse(s.unreadable.value)
        assertTrue(SealedFile.isSealed(File(dir, "saved.json")))
        assertEquals(null, old.value)
        // Changes go to the file, not back to the settings store.
        s.update { "$it+1" }
        assertEquals(null, old.value)
        val again = store(dir, old)
        again.awaitReady()
        assertEquals("stops+1", again.data.value)
    }

    @Test
    fun withoutAKeyNothingMovesAndNothingIsWrittenUnencrypted() = runBlocking {
        val dir = tempDir()
        val old = FakeOld("stops")
        val s = store(dir, old, FakeWrapper(broken = true))
        s.awaitReady()
        assertEquals("stops", s.data.value)
        assertFalse(s.update { "more" })
        assertEquals("stops", s.data.value)
        assertEquals("stops", old.value)
        assertTrue(dir.list()!!.isEmpty())
        // A later start with a working Keystore moves it.
        val later = store(dir, old)
        later.awaitReady()
        waitFor { old.value == null }
        assertEquals("stops", later.data.value)
        assertTrue(SealedFile.isSealed(File(dir, "saved.json")))
    }

    /** The move into the file is part of the start, but nothing waits for it. */
    private suspend fun waitFor(what: () -> Boolean) = kotlinx.coroutines.withTimeout(5_000) { while (!what()) kotlinx.coroutines.delay(5) }

    @Test
    fun valuesThatCantAllBeReadAreNotMoved() = runBlocking {
        val dir = tempDir()
        val old = FakeOld("part", complete = false)
        val s = store(dir, old)
        s.awaitReady()
        assertEquals("part", s.data.value)
        assertEquals("part", old.value)
        assertFalse(File(dir, "saved.json").exists())
        // Something new is saved in the file; what couldn't be read stays where it was.
        assertTrue(s.update { "part and new" })
        assertEquals("part", old.value)
        val next = store(dir, old)
        next.awaitReady()
        assertEquals("part and new", next.data.value)
        assertEquals("part", old.value)
    }

    @Test
    fun aMoveThatCantBeWrittenLeavesTheOldValuesInUse() = runBlocking {
        val dir = tempDir()
        // The temporary file can't be written (it's a folder with something in it).
        File(dir, "saved.json.tmp").apply { mkdirs(); File(this, "x").writeText("x") }
        val old = FakeOld("stops")
        val s = store(dir, old)
        s.awaitReady()
        assertEquals("stops", s.data.value)
        assertEquals("stops", old.value)
        assertFalse(File(dir, "saved.json").exists())
        assertFalse(s.update { "new" })
        assertEquals("not saved, so it doesn't look saved", "stops", s.data.value)
        assertEquals("stops", old.value)
    }

    @Test
    fun oldValuesLeftBehindAfterTheMoveAreRemovedAtTheNextStart() = runBlocking {
        val dir = tempDir()
        val old = FakeOld("stops", failClear = true)
        val s = store(dir, old)
        s.awaitReady()
        assertEquals("stops", s.data.value)
        assertEquals("stops", old.value)
        assertTrue(File(dir, "saved.json").exists())
        old.failClear = false
        val next = store(dir, old)
        next.awaitReady()
        assertEquals("stops", next.data.value)
        assertEquals(null, old.value)
        // Old values that say something else than the file are never deleted, and the file wins.
        old.value = "something else"
        val third = store(dir, old)
        third.awaitReady()
        assertEquals("stops", third.data.value)
        assertEquals("something else", old.value)
    }

    @Test
    fun aFileThatCantBeOpenedIsNeverWrittenOverOrDeleted() = runBlocking {
        val dir = tempDir()
        val first = store(dir, FakeOld("stops"))
        first.awaitReady()
        val onDisk = File(dir, "saved.json").readBytes()
        val keyOnDisk = File(dir, DataKeyStore.FILE).readBytes()
        // The Keystore key is gone (another one answers).
        val old = FakeOld()
        val s = store(dir, old, FakeWrapper(secret = 9))
        s.awaitReady()
        assertTrue(s.unreadable.value)
        assertEquals("", s.data.value)
        s.update { "overwrite" }
        assertEquals("", s.data.value)
        assertArrayEquals(onDisk, File(dir, "saved.json").readBytes())
        assertArrayEquals(keyOnDisk, File(dir, DataKeyStore.FILE).readBytes())
        assertEquals(null, old.value)
        // Starting empty keeps both aside, and saving works again with a new key.
        s.startEmpty()
        assertFalse(s.unreadable.value)
        fun kept(name: String) = dir.listFiles()!!.filter { it.name.startsWith("$name.unreadable-") }.map { it.readBytes().toList() }
        assertEquals(listOf(onDisk.toList()), kept("saved.json"))
        assertTrue(keyOnDisk.toList() in kept(DataKeyStore.FILE))
        assertTrue(s.update { "fresh" })
        assertTrue(SealedFile.isSealed(File(dir, "saved.json")))
        val again = store(dir, old, FakeWrapper(secret = 9))
        again.awaitReady()
        assertEquals("fresh", again.data.value)
    }

    @Test
    fun aDamagedFileIsUnreadableToo() = runBlocking {
        val dir = tempDir()
        File(dir, "saved.json").writeText("!not saved data")
        val s = store(dir, FakeOld())
        s.awaitReady()
        assertTrue(s.unreadable.value)
        s.update { "x" }
        assertEquals("!not saved data", File(dir, "saved.json").readText())
    }

    @Test
    fun anOrdinaryFileIsReadAndThenSealed() = runBlocking {
        val dir = tempDir()
        File(dir, "saved.json").writeText("plain")
        val s = store(dir, FakeOld())
        s.awaitReady()
        assertEquals("plain", s.data.value)
        assertTrue(SealedFile.isSealed(File(dir, "saved.json")))
    }

    @Test
    fun aCompleteTemporaryCopyIsPutBackWhenTheFileIsMissing() = runBlocking {
        val dir = tempDir()
        val first = store(dir, FakeOld("stops"))
        first.awaitReady()
        assertTrue(File(dir, "saved.json").renameTo(File(dir, "saved.json.tmp")))
        val s = store(dir, FakeOld())
        s.awaitReady()
        assertEquals("stops", s.data.value)
        assertTrue(File(dir, "saved.json").exists())
    }

    /** The newest save never took the file's place, and can't now either: it is the only copy there is. */
    @Test
    fun theOnlyCopyIsNeverTakenForNothingSaved() = runBlocking {
        val dir = tempDir()
        store(dir, FakeOld("stops")).awaitReady()
        val file = File(dir, "saved.json")
        waitFor { file.exists() }
        val tmp = File(dir, "saved.json.tmp")
        assertTrue(file.renameTo(tmp))
        val before = tmp.readBytes()
        // Nothing in this folder can be renamed.
        assertTrue(dir.setWritable(false))
        try {
            val s = store(dir, FakeOld())
            s.awaitReady()
            assertTrue(s.unreadable.value)
            assertFalse(s.update { "new" })
            assertTrue(before.contentEquals(tmp.readBytes()))
            dir.setWritable(true)
            s.retry()
            waitFor { !s.unreadable.value }
            assertEquals("stops", s.data.value)
        } finally {
            dir.setWritable(true)
        }
    }

    @Test
    fun aFirstSaveThatWasCutOffDoesntCloseTheApp() = runBlocking {
        val dir = tempDir()
        val first = store(dir, FakeOld("stops"))
        first.awaitReady()
        val file = File(dir, "saved.json")
        waitFor { file.exists() }
        val half = file.readBytes().dropLast(3).toByteArray()
        assertTrue(file.delete())
        File(dir, "saved.json.tmp").writeBytes(half)
        val s = store(dir, FakeOld())
        s.awaitReady()
        assertFalse(s.unreadable.value)
        assertTrue(s.update { "new" })
        // Kept, not deleted.
        val kept = dir.listFiles()!!.single { it.name.startsWith("saved.json.cutoff-") }
        assertTrue(half.contentEquals(kept.readBytes()))
        // Without its key nobody can say that it was cut off.
        assertTrue(file.delete())
        File(dir, "saved.json.tmp").writeBytes(half)
        val busy = store(dir, FakeOld(), FakeWrapper(broken = true))
        busy.awaitReady()
        assertTrue(busy.unreadable.value)
        assertTrue(half.contentEquals(File(dir, "saved.json.tmp").readBytes()))
    }

    /** Two keys: the one the released version used dies, and comes back after you started empty (twice). */
    @Test
    fun whatWasSetAsideJoinsTheRestOnceItOpens() = runBlocking {
        val dir = tempDir()
        val hw = object : KeyWrapper {
            var made = 0
            val dead = HashSet<Int>()
            override fun wrap(plain: ByteArray) = byteArrayOf((++made).toByte()) + plain
            override fun unwrap(wrapped: ByteArray) = if (wrapped[0].toInt() in dead) error("dead") else wrapped.drop(1).toByteArray()
        }
        for (text in listOf("first", "second")) {
            val s = store(dir, FakeOld(), hw)
            s.awaitReady()
            if (s.unreadable.value) s.startEmpty()
            assertTrue(s.update { text })
            hw.dead += (1..hw.made)
        }
        val s = store(dir, FakeOld(), hw)
        s.awaitReady()
        assertTrue(s.unreadable.value)
        s.startEmpty()
        assertTrue(s.update { "third" })
        assertEquals(2, dir.list()!!.count { it.startsWith("saved.json.unreadable") })
        hw.dead.clear()
        val back = store(dir, FakeOld(), hw)
        back.awaitReady()
        assertEquals(setOf("first", "second", "third"), back.data.value.split("+").toSet())
        assertEquals(0, dir.list()!!.count { it.startsWith("saved.json.unreadable") })
        val next = store(dir, FakeOld(), hw)
        next.awaitReady()
        assertEquals("saved with the rest", back.data.value, next.data.value)
    }

    @Test
    fun aBusyKeystoreIsNotALostOne() = runBlocking {
        val dir = tempDir()
        store(dir, FakeOld("stops")).awaitReady()
        waitFor { File(dir, "saved.json").exists() }
        val before = dir.listFiles()!!.associate { it.name to it.readBytes().toList() }
        val hw = FakeWrapper(broken = true).apply { busy = true }
        val s = store(dir, FakeOld(), hw)
        s.awaitReady()
        assertTrue(s.unreadable.value)
        assertFalse("only busy: starting empty isn't offered", s.mayStartEmpty.value)
        assertFalse(s.update { "x" })
        s.retry()
        waitFor { s.mayStartEmpty.value }
        assertEquals(before, dir.listFiles()!!.associate { it.name to it.readBytes().toList() })
        hw.broken = false
        s.retry()
        waitFor { !s.unreadable.value }
        assertEquals("stops", s.data.value)
        waitFor { !s.mayStartEmpty.value }
    }

    @Test
    fun aSealedFileWithoutAnyKeyFileIsLostNotAFirstStart() = runBlocking {
        val dir = tempDir()
        store(dir, FakeOld("stops")).awaitReady()
        waitFor { File(dir, "saved.json").exists() }
        dir.listFiles()!!.filter { it.name.startsWith("data.key") }.forEach { it.delete() }
        val before = File(dir, "saved.json").readBytes()
        val s = store(dir, FakeOld())
        s.awaitReady()
        assertTrue(s.unreadable.value)
        assertTrue(s.mayStartEmpty.value)
        assertFalse(s.update { "x" })
        assertTrue(before.contentEquals(File(dir, "saved.json").readBytes()))
    }
}
