package com.phoneuse.agent

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Additional argument validation for Local Lite open_app.
 *
 * Installed-app verification is required separately
 * before Android launch.
 */
internal object LocalLiteOpenAppPolicy {

    private val allowedKeys = setOf(
        "package",
        "name",
        "fresh"
    )

    fun validate(args: JsonObject): Boolean {
        if (args.keys.any { it !in allowedKeys }) {
            return false
        }

        val pkg = args["package"]
        val name = args["name"]

        if ((pkg == null) == (name == null)) {
            return false
        }

        val target = pkg ?: name ?: return false

        val text = target as? JsonPrimitive
            ?: return false

        if (!text.isString || text.content.isBlank()) {
            return false
        }

        val fresh = args["fresh"]

        if (fresh != null) {
            val value = fresh as? JsonPrimitive
                ?: return false

            if (value.isString) return false

            if (value.content != "true" &&
                value.content != "false"
            ) {
                return false
            }
        }

        return true
    }
}
