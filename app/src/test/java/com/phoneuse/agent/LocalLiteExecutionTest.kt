package com.phoneuse.agent

import com.phoneuse.model.InputItem
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLiteExecutionTest {

    private fun executor(
        device: FakeDeviceController
    ): ToolExecutor {
        return ToolExecutor(
            device,
            FakeUserGate(),
            localLiteEnabled = true
        )
    }

    private fun call(
        name: String,
        args: String = "{}"
    ): InputItem.FunctionCall {
        return InputItem.FunctionCall(
            "test-call",
            name,
            args
        )
    }

    @Test
    fun rejectsUnauthorizedDirectTool() = runTest {
        val device = FakeDeviceController(
            listOf(
                com.phoneuse.screen.ScreenSnapshot(
                    "com.test",
                    1080,
                    2400,
                    emptyList()
                )
            )
        )
        val executor = executor(device)

        val result = executor.execute(
            call("tap", """{"index":1}"""),
            null
        )

        assertEquals(
            ActionFact.Failed,
            result.fact
        )

        assertTrue(
            result.output.contains("not allowed")
        )

        assertTrue(device.calls.isEmpty())
    }

    @Test
    fun rejectsBatchTool() = runTest {
        val device = FakeDeviceController(
            listOf(
                com.phoneuse.screen.ScreenSnapshot(
                    "com.test",
                    1080,
                    2400,
                    emptyList()
                )
            )
        )
        val executor = executor(device)

        val result = executor.execute(
            call(
                "batch",
                """{"actions":[{"tool":"tap","args":{"index":1}}]}"""
            ),
            null
        )

        assertEquals(
            ActionFact.Failed,
            result.fact
        )

        assertTrue(
            result.output.contains("not allowed")
        )

        assertTrue(device.calls.isEmpty())
    }

    @Test
    fun rejectsUnsafeRouteBeforeScreenRead() = runTest {
        val device = FakeDeviceController(
            listOf(
                com.phoneuse.screen.ScreenSnapshot(
                    "com.test",
                    1080,
                    2400,
                    emptyList()
                )
            )
        )
        val executor = executor(device)

        val actions = Json.parseToJsonElement(
            """[{"tool":"type_text","args":{"text":"test"}}]"""
        ) as JsonArray

        val result = executor.replayRoute(
            actions,
            null
        )

        assertEquals(
            ActionFact.Failed,
            result.fact
        )

        assertTrue(
            result.output.contains("route not allowed")
        )

        assertTrue(device.calls.isEmpty())
    }

    @Test
    fun rejectsUnknownTool() = runTest {
        val device = FakeDeviceController(
            listOf(
                com.phoneuse.screen.ScreenSnapshot(
                    "com.test",
                    1080,
                    2400,
                    emptyList()
                )
            )
        )
        val executor = executor(device)

        val result = executor.execute(
            call("unknown_tool"),
            null
        )

        assertEquals(
            ActionFact.Failed,
            result.fact
        )

        assertTrue(device.calls.isEmpty())
    }
}
