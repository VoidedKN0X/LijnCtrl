package com.vknxworks.lijnctrl.data.api

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RefusesKeyTest {
    @Test fun onlyDeLijnsOwnNoCounts() {
        assertTrue(refusesKey(401, """{ "statusCode": 401, "message": "Access denied due to invalid subscription key." }""", null))
        assertTrue(refusesKey(401, "", "AzureApiManagementKey realm=\"https://api.delijn.be\",name=\"Ocp-Apim-Subscription-Key\""))
        // Something in between: a login page, an empty answer, another program's words.
        assertFalse(refusesKey(401, "<html>login</html>", null))
        assertFalse(refusesKey(401, "", "Basic realm=\"proxy\""))
        assertFalse(refusesKey(401, """{"error":"unauthorized"}""", null))
        assertFalse(refusesKey(403, """{"statusCode":403}""", null))
        assertFalse(refusesKey(500, """{"statusCode":500}""", null))
    }
}
