package com.phoneuse.agent

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLiteOpenAppPolicyTest {

    private fun valid(json: String): Boolean {
        val args = Json.parseToJsonElement(json) as JsonObject
        return LocalLiteOpenAppPolicy.validate(args)
    }

    @Test
    fun acceptsValidPackage() {
        assertTrue(valid("""{"package":"com.android.settings"}"""))
    }

    @Test
    fun acceptsValidName() {
        assertTrue(valid("""{"name":"Settings"}"""))
    }

    @Test
    fun acceptsBooleanFresh() {
        assertTrue(
            valid("""{"package":"com.android.settings","fresh":true}""")
        )
    }

    @Test
    fun rejectsBothPackageAndName() {
        assertFalse(
            valid("""{"package":"com.android.settings","name":"Settings"}""")
        )
    }

    @Test
    fun rejectsMissingTarget() {
        assertFalse(valid("""{}"""))
    }

    @Test
    fun rejectsUnknownArguments() {
        assertFalse(
            valid("""{"package":"com.android.settings","extra":1}""")
        )
    }

    @Test
    fun rejectsStringFresh() {
        assertFalse(
            valid("""{"package":"com.android.settings","fresh":"true"}""")
        )
    }

    @Test
    fun rejectsBlankTarget() {
        assertFalse(valid("""{"name":" "}"""))
    }
}
