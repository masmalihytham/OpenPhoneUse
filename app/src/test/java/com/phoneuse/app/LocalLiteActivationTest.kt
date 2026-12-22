package com.phoneuse.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLiteActivationTest {

    private fun backend(
        mode: AuthMode = AuthMode.COMPATIBLE,
        model: String = "Qwen3.5-2B",
        url: String = "http://127.0.0.1:8080/v1"
    ): ModelBackend.Chat {
        val selection = ModelSelection(
            mode = mode,
            main = model,
            light = null,
            baseUrl = url
        )

        return ModelBackend.Chat(
            selection,
            ModelProviders.compatibleEndpoint(url),
            "test-key"
        )
    }

    @Test
    fun acceptsExplicitLocalAppMode() {
        assertTrue(
            LocalLiteActivation.eligible(
                true,
                Source.APP,
                backend()
            )
        )
    }

    @Test
    fun disabledByDefault() {
        assertFalse(
            LocalLiteActivation.eligible(
                false,
                Source.APP,
                backend()
            )
        )
    }

    @Test
    fun rejectsOtherSources() {
        for (source in listOf(
            Source.ASSIST,
            Source.CARD,
            Source.ROUTINE
        )) {
            assertFalse(
                LocalLiteActivation.eligible(
                    true,
                    source,
                    backend()
                )
            )
        }
    }

    @Test
    fun rejectsNonLocalEndpoints() {
        val urls = listOf(
            "https://example.com/v1",
            "http://localhost:8080/v1",
            "http://127.0.0.1:9000/v1",
            "http://127.0.0.1:8080/other",
            "http://127.0.0.1:8080/v1?x=1"
        )

        for (url in urls) {
            assertFalse(
                LocalLiteActivation.eligible(
                    true,
                    Source.APP,
                    backend(url = url)
                )
            )
        }
    }

    @Test
    fun rejectsEmptyModel() {
        assertFalse(
            LocalLiteActivation.eligible(
                true,
                Source.APP,
                backend(model = "")
            )
        )
    }

    @Test
    fun rejectsOtherAuthModes() {
        assertFalse(
            LocalLiteActivation.eligible(
                true,
                Source.APP,
                backend(mode = AuthMode.GEMINI)
            )
        )
    }
}
