package com.vknxworks.lijnctrl.ui.components

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

/** What a page shows when a newer load replaces a running one. */
class CatchingLoadTest {
    private var shown: String? = null
    private var error: String? = null

    private suspend fun load(answer: CompletableDeferred<String>, late: Boolean = false) {
        error = null
        catchingLoad { if (late) withContext(NonCancellable) { answer.await() } else answer.await() }
            .onSuccess { shown = it }
            .onFailure { error = it.message }
    }

    private fun CoroutineScope.replaced(late: Boolean): Triple<CompletableDeferred<String>, CompletableDeferred<String>, Job> {
        val first = CompletableDeferred<String>()
        val second = CompletableDeferred<String>()
        val old = launch(Dispatchers.Unconfined) { load(first, late) }
        old.cancel()
        launch(Dispatchers.Unconfined) { load(second) }
        return Triple(first, second, old)
    }

    @Test fun `the replaced load ends without a message`() = runBlocking {
        val (_, second) = replaced(late = false)
        assertNull(error)
        second.complete("second")
        assertEquals("second", shown)
        assertNull(error)
    }

    @Test fun `an answer of the replaced load after the newer one is left out`() = runBlocking {
        val (first, second) = replaced(late = true)
        second.complete("second")
        first.complete("first")
        assertEquals("second", shown)
        assertNull(error)
    }

    @Test fun `an answer of the replaced load before the newer one is left out`() = runBlocking {
        val (first, second) = replaced(late = true)
        first.complete("first")
        assertNull(shown)
        second.complete("second")
        assertEquals("second", shown)
        assertNull(error)
    }

    @Test fun `a real fault is still shown`() = runBlocking {
        val answer = CompletableDeferred<String>()
        launch(Dispatchers.Unconfined) { load(answer) }
        answer.completeExceptionally(IOException("no connection"))
        assertEquals("no connection", error)
    }
}
