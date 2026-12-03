package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.security.SecurityManager
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun readAppNameMatchesParsiBan() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("پارسی‌بان", appName)
    }

    @Test
    fun themesAndFontsAreCompletelyConfigured() {
        assertEquals(14, AppThemeOption.entries.size)
        assertEquals(AppThemeOption.DARK_BROWN, AppThemeOption.fromId(null))
        assertEquals(6, AppFontOption.entries.size)
    }

    @Test
    fun securityManagerPinHmacDelimiterAndBackoffWorkProperly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sec = SecurityManager(context, allowUnitTestKeyOverride = true)

        // Salted PIN verification
        val salt = sec.generateSaltBase64()
        val hash = sec.hashPin("4829", salt)
        assertTrue(sec.verifyPin("4829", salt, hash))
        assertFalse(sec.verifyPin("1111", salt, hash))

        // Delimiter injection resistance: fields containing '|' must not collide with split fields
        val p1 = sec.canonicalPayload("exam1", "a|b", "c")
        val p2 = sec.canonicalPayload("exam1", "a", "b|c")
        assertNotEquals(p1, p2)
        val sig = sec.signPayload(p1)
        assertTrue(sec.verifyPayload(p1, sig))
        assertFalse(sec.verifyPayload(p2, sig))

        // Exponential backoff schedule
        assertEquals(0L, sec.computeLockoutDurationMs(0))
        assertEquals(0L, sec.computeLockoutDurationMs(2))
        assertEquals(15_000L, sec.computeLockoutDurationMs(3))
        assertEquals(30_000L, sec.computeLockoutDurationMs(4))
        assertEquals(60_000L, sec.computeLockoutDurationMs(5))
        assertEquals(120_000L, sec.computeLockoutDurationMs(6))
    }
}
