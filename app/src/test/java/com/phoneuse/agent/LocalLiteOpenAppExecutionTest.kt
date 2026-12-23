package com.phoneuse.agent

import com.phoneuse.model.InputItem
import com.phoneuse.screen.ScreenSnapshot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLiteOpenAppExecutionTest {

    private fun device() = FakeDeviceController(
        listOf(ScreenSnapshot("com.test", 1080, 2400, emptyList()))
    ).apply {
        apps = listOf(AppInfo("com.android.settings", "Settings"))
    }

    private fun executor(device: FakeDeviceController) =
        ToolExecutor(
            device,
            FakeUserGate(),
            localLiteEnabled = true,
            registry = LocalLiteToolRegistry::modules
        )

    private fun call(args: String) =
        InputItem.FunctionCall("test", "open_app", args)

    @Test
    fun rejectsUnknownPackageBeforeLaunch() = runTest {
        val dev = device()

        val result = executor(dev).execute(
            call("""{"package":"com.unknown.app"}"""),
            null
        )

        assertTrue(result.output.contains("app not installed"))
        assertFalse(dev.calls.any { it.startsWith("launchApp") })
    }

    @Test
    fun rejectsConflictingTargetArguments() = runTest {
        val dev = device()

        val result = executor(dev).execute(
            call("""{"package":"com.android.settings","name":"Other"}"""),
            null
        )

        assertTrue(result.output.contains("invalid open_app"))
        assertFalse(dev.calls.any { it.startsWith("launchApp") })
    }

    @Test
    fun rejectsUnexpectedArguments() = runTest {
        val dev = device()

        val result = executor(dev).execute(
            call("""{"package":"com.android.settings","extra":1}"""),
            null
        )

        assertTrue(result.output.contains("invalid open_app"))
        assertFalse(dev.calls.any { it.startsWith("launchApp") })
    }

    @Test
    fun acceptsInstalledPackage() = runTest {
        val dev = device()

        executor(dev).execute(
            call("""{"package":"com.android.settings"}"""),
            null
        )

        assertTrue(dev.calls.any {
            it == "launchApp(com.android.settings)"
        })
    }
}
