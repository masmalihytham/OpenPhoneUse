package com.phoneuse.agent

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal object LocalLitePolicy {

    private val allowedTools = setOf(
        "get_screen",
        "screenshot",
        "list_apps",
        "open_app",
        "wait",
        "finish"
    )

    fun isAllowed(tool: String): Boolean {
        return tool in allowedTools
    }

    fun validateTool(tool: String): Boolean {
        return isAllowed(tool)
    }

    fun validateBatch(actions: JsonArray): Boolean {
        if (actions.isEmpty()) return false

        return actions.all { action ->
            val obj = action as? JsonObject
                ?: return@all false

            val name = obj["tool"] as? JsonPrimitive
                ?: return@all false

            name.isString && isAllowed(name.content)
        }
    }

    fun validateRoute(actions: JsonArray): Boolean {
        return validateBatch(actions)
    }
}
