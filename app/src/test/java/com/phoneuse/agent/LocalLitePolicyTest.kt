package com.phoneuse.agent

import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class LocalLitePolicyTest {

    @Test
    fun allowsApprovedTools() {
        assertTrue(LocalLitePolicy.validateTool("get_screen"))
        assertTrue(LocalLitePolicy.validateTool("screenshot"))
        assertTrue(LocalLitePolicy.validateTool("open_app"))
    }

    @Test
    fun rejectsUnknownTools() {
        assertFalse(LocalLitePolicy.validateTool("delete_file"))
        assertFalse(LocalLitePolicy.validateTool("send_sms"))
        assertFalse(LocalLitePolicy.validateTool("tap"))
        assertFalse(LocalLitePolicy.validateTool("batch"))
        assertFalse(LocalLitePolicy.validateTool("run_route"))
    }

    @Test
    fun acceptsAllowedBatchActions() {
        val actions = JsonArray(
            listOf(
                buildJsonObject {
                    put("tool", "open_app")
                },
                buildJsonObject {
                    put("tool", "wait")
                }
            )
        )

        assertTrue(LocalLitePolicy.validateBatch(actions))
    }

    @Test
    fun rejectsUnsafeBatchActions() {
        val actions = JsonArray(
            listOf(
                buildJsonObject {
                    put("tool", "open_app")
                },
                buildJsonObject {
                    put("tool", "type_text")
                }
            )
        )

        assertFalse(LocalLitePolicy.validateBatch(actions))
        assertFalse(LocalLitePolicy.validateRoute(actions))
    }

    @Test
    fun rejectsMalformedActions() {
        assertFalse(LocalLitePolicy.validateBatch(JsonArray(emptyList())))

        val malformed = JsonArray(
            listOf(
                buildJsonObject {
                    put("args", "missing_tool")
                }
            )
        )

        assertFalse(LocalLitePolicy.validateBatch(malformed))
    }
}
