package com.phoneuse.agent

import com.phoneuse.model.ToolSpec
import kotlinx.serialization.json.JsonObject

/**
 * Experimental selective registry for Local Lite.
 *
 * Preserves the original module order.
 * Does not modify the Full Mode registry.
 */
internal object LocalLiteToolRegistry {

    fun modules(deps: ToolDeps): List<ToolModule> {
        return ToolRegistry.modules(deps)
            .mapNotNull { module ->

                val allowed = module.offered.filterTo(
                    LinkedHashSet()
                ) { name ->
                    LocalLitePolicy.isAllowed(name)
                }

                if (allowed.isEmpty()) {
                    null
                } else {
                    FilteredModule(module, allowed)
                }
            }
    }

    private class FilteredModule(
        private val original: ToolModule,
        private val allowed: Set<String>
    ) : ToolModule {

        override val specs: List<ToolSpec> =
            original.specs.filter { spec ->
                spec.name in allowed
            }

        override val offered: Set<String> =
            allowed

        override val userText: Set<String> =
            original.userText.intersect(allowed)

        override fun handles(name: String): Boolean {
            return name in allowed &&
                original.handles(name)
        }

        override suspend fun run(
            name: String,
            args: JsonObject,
            context: ToolContext
        ): ToolResult {

            if (!LocalLitePolicy.validateTool(name)) {
                return ToolResult(
                    "ERROR: Local Lite: tool not allowed",
                    null,
                    null,
                    null,
                    fact = ActionFact.Failed
                )
            }

            return original.run(name, args, context)
        }
    }
}
