package com.vknxworks.lijnctrl.ui.nav

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HandingTest {
    private val pending = MutableStateFlow<String?>(null)
    private val opened = ArrayList<String>()
    private var lookup = CompletableDeferred<Unit>()

    private fun CoroutineScope.page(): Job = launch {
        pending.handEach(ready = {}) { r -> lookup.await(); { opened += r } }
    }

    private suspend fun settle() = repeat(20) { yield() }

    @Test fun aRequestThatNeedsALookupStillOpens() = runBlocking {
        val page = page()
        pending.value = "alice"
        settle()
        assertEquals(emptyList<String>(), opened)
        lookup.complete(Unit)
        settle()
        assertEquals(listOf("alice"), opened)
        assertNull(pending.value)
        page.cancelAndJoin()
    }

    @Test fun theSameRequestAgainOpensAgain() = runBlocking {
        lookup.complete(Unit)
        val page = page()
        repeat(2) { pending.value = "alice"; settle() }
        assertEquals(listOf("alice", "alice"), opened)
        page.cancelAndJoin()
    }

    @Test fun cutOffDuringTheLookupItOpensOnceTheNextTime() = runBlocking {
        val first = page()
        pending.value = "alice"
        settle()
        first.cancelAndJoin()
        assertEquals("alice", pending.value)
        lookup.complete(Unit)
        val second = page()
        settle()
        assertEquals(listOf("alice"), opened)
        second.cancelAndJoin()
    }

    @Test fun aNewerRequestTakesThePlaceOfOneStillLookedUp() = runBlocking {
        val page = page()
        pending.value = "alice"
        settle()
        pending.value = "bob"
        lookup.complete(Unit)
        settle()
        assertEquals(listOf("bob"), opened)
        page.cancelAndJoin()
    }
}
