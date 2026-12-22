package com.phoneuse.agent

import com.phoneuse.screen.ScreenSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLiteToolRegistryTest {

    private fun device() = FakeDeviceController(
        listOf(
            ScreenSnapshot(
                "com.test",
                1080,
                2400,
                emptyList()
            )
        )
    )

    private fun fullExecutor() = ToolExecutor(
        device(),
        FakeUserGate()
    )

    private fun liteExecutor() = ToolExecutor(
        device(),
        FakeUserGate(),
        registry = LocalLiteToolRegistry::modules,
        localLiteEnabled = true
    )

    @Test
    fun onlyAllowedToolsAreOffered() {
        val names = liteExecutor().specs.map { it.name }

        assertTrue(names.isNotEmpty())
        assertTrue(names.all(LocalLitePolicy::isAllowed))
        assertTrue("finish" in names)

        assertFalse("tap" in names)
        assertFalse("batch" in names)
        assertFalse("run_route" in names)
        assertFalse("send_sms" in names)
    }

    @Test
    fun preservesOriginalToolOrder() {
        val full = fullExecutor().specs.map { it.name }
        val lite = liteExecutor().specs.map { it.name }

        assertEquals(
            full.filter(LocalLitePolicy::isAllowed),
            lite
        )
    }

    @Test
    fun fullModeStillOffersOriginalTools() {
        val full = fullExecutor().specs.map { it.name }
        val lite = liteExecutor().specs.map { it.name }

        assertTrue("tap" in full)
        assertTrue("finish" in full)
        assertTrue(full.size > lite.size)
    }

    @Test
    fun policyRejectsCompositeTools() {
        assertFalse(LocalLitePolicy.isAllowed("batch"))
        assertFalse(LocalLitePolicy.isAllowed("run_route"))
        assertTrue(LocalLitePolicy.isAllowed("finish"))
    }
}
