package com.phoneuse.model

import com.phoneuse.agent.FakeDeviceController
import com.phoneuse.agent.FakeUserGate
import com.phoneuse.agent.LocalLitePrompt
import com.phoneuse.agent.LocalLiteToolRegistry
import com.phoneuse.agent.ToolExecutor
import com.phoneuse.screen.ScreenSnapshot
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLiteContextTest {

    @Test
    fun measureLocalLiteRequest() {
        val screen = ScreenSnapshot(
            "com.test",
            1080,
            2400,
            emptyList()
        )

        val executor = ToolExecutor(
            FakeDeviceController(listOf(screen)),
            FakeUserGate(),
            registry = LocalLiteToolRegistry::modules,
            localLiteEnabled = true
        )

        val specs = executor.specs

        val client = ChatCompletionsClient(
            ChatCompletionsClient.Endpoint(
                "http://127.0.0.1:8080/v1/",
                "Unauthorized"
            ),
            "",
            ModelOptions(
                model = "Qwen3.5-2B",
                fast = false,
                effort = "low"
            ),
            OkHttpClient()
        )

        val request = client.body(
            instructions = LocalLitePrompt.INSTRUCTIONS,
            input = listOf(
                InputItem.UserText("افتح الإعدادات")
            ),
            tools = specs,
            effort = "low"
        )

        val json = Json.parseToJsonElement(request).jsonObject

        val toolsJson = json["tools"]!!.jsonArray.toString()
        val prompt = LocalLitePrompt.INSTRUCTIONS


        val output = java.io.File(
            "build/local-lite-request.json"
        )

        output.parentFile.mkdirs()
        output.writeText(request, Charsets.UTF_8)

        println("REQUEST_EXPORT_OK")

        println("LOCAL_LITE_CONTEXT_METRICS")
        println("TOOL_COUNT=${specs.size}")
        println("PROMPT_BYTES=${prompt.toByteArray().size}")
        println("TOOLS_BYTES=${toolsJson.toByteArray().size}")
        println("REQUEST_BYTES=${request.toByteArray().size}")

        assertTrue(specs.isNotEmpty())
        assertEquals(specs.size, json["tools"]!!.jsonArray.size)
        assertTrue(request.isNotBlank())
    }
}
