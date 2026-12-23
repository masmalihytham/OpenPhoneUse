package com.phoneuse.app

import java.net.URI

/**
 * Eligibility gate for experimental Local Lite.
 *
 * Does not enable Local Lite by itself.
 * Model identity and server readiness require
 * separate verification before live execution.
 */
internal object LocalLiteActivation {

    fun eligible(
        enabled: Boolean,
        source: Source,
        backend: ModelBackend
    ): Boolean {
        if (!enabled) return false
        if (source != Source.APP) return false
        if (backend !is ModelBackend.Chat) return false
        if (backend.mode != AuthMode.COMPATIBLE) return false
        if (backend.selection.main.isBlank()) return false

        return isLocalEndpoint(
            backend.selection.baseUrl
        )
    }

    private fun isLocalEndpoint(url: String): Boolean {
        val uri = try {
            URI(url)
        } catch (_: Exception) {
            return false
        }

        return uri.scheme == "http" &&
            uri.host == "127.0.0.1" &&
            uri.port == 8080 &&
            uri.path.trimEnd('/') == "/v1" &&
            uri.rawUserInfo == null &&
            uri.rawQuery == null &&
            uri.rawFragment == null
    }
}
