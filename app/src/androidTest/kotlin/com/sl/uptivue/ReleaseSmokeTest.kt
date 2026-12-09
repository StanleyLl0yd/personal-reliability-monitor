package com.sl.uptivue

import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReleaseSmokeTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val device = UiDevice.getInstance(instrumentation)

    @Before fun launch() {
        assertEquals("com.sl.uptivue", context.packageName)
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE)
        val intent = requireNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        expect(R.string.coverage_unknown)
    }

    private fun expect(id: Int) {
        val label = context.getString(id)
        assertTrue("Missing: $label", device.wait(Until.hasObject(By.text(label)), 15_000))
    }

    private fun tap(id: Int) {
        expect(id)
        device.findObject(By.text(context.getString(id))).click()
    }

    @Test fun recordAndInspect() {
        tap(R.string.diagnostics)
        expect(R.string.test_explanation)
        tap(R.string.record_test)
        expect(R.string.test_recorded)
        tap(R.string.history)
        expect(R.string.point_coverage)
        tap(R.string.settings)
        tap(R.string.dark_theme)
        device.waitForIdle()
        tap(R.string.back)
    }

    @Test fun verifyRetainedAndDelete() {
        tap(R.string.history)
        expect(R.string.point_coverage)
        tap(R.string.delete_tests)
        expect(R.string.no_tests)
        tap(R.string.overview)
        expect(R.string.coverage_unknown)
    }
}
