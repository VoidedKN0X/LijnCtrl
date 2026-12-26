package com.vknxworks.lijnctrl.alerts

import com.vknxworks.lijnctrl.data.api.DeLijnApi
import com.vknxworks.lijnctrl.data.api.SignIns
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A bus alert asks De Lijn once with a key that had been refused, each check in a new process. */
class BusAlertAskTest {
    private class No : Exception()

    private var kept = setOf(SignIns.API)
    private var sent = 0
    private var stored = DeLijnApi.JSON.encodeToString(
        BusAlert.serializer(),
        BusAlert(BusAlertRequest(entity = "1", stop = "2", stopName = "Papa", line = "3", direction = "HEEN", trip = "4", lineLabel = "5", destination = "Quebec", minutesBefore = 5), 0, false),
    )

    private fun check(answer: () -> Unit) = runBlocking {
        val signIns = SignIns({ kept }, { kept = it })
        val alert = DeLijnApi.JSON.decodeFromString(BusAlert.serializer(), stored)
        if (!alert.asked) signIns.tryAgain(SignIns.API)
        runCatching { signIns.of(SignIns.API).send({ No() }, { it is No }) { sent++; answer() } }
        stored = DeLijnApi.JSON.encodeToString(BusAlert.serializer(), alert.afterAsking(signIns.of(SignIns.API).isRefused))
        DeLijnApi.JSON.decodeFromString(BusAlert.serializer(), stored).asked
    }

    @Test fun noAnswerAndTheNextCheckAsksAgain() {
        assertFalse(check { throw IOException() })
        assertFalse(check { throw IOException() })
        assertTrue(check { throw No() })
        assertEquals(3, sent)
        repeat(3) { assertTrue(check { throw No() }) }
        assertEquals(3, sent)
    }

    @Test fun acceptedAndNothingIsHeldBack() {
        assertFalse(check { })
        assertEquals(emptySet<String>(), kept)
        assertFalse(check { })
        assertEquals(2, sent)
    }
}
