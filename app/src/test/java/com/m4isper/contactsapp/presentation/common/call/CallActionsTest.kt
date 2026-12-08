package com.m4isper.contactsapp.presentation.common.call

import android.Manifest
import android.app.Application
import android.content.ContextWrapper
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Звонок, дайлер и откат на дайлер без разрешения CALL_PHONE. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CallActionsTest {
    private val application: Application get() = RuntimeEnvironment.getApplication()

    @Test
    fun `place call starts a call intent`() {
        val started = placeCall(application, "79210000000")

        assertTrue(started)
        val intent = shadowOf(application).nextStartedActivity
        assertEquals(Intent.ACTION_CALL, intent.action)
        assertEquals("tel:79210000000", intent.data.toString())
    }

    @Test
    fun `place call reports failure when the activity cannot start`() {
        val failing =
            object : ContextWrapper(application) {
                override fun startActivity(intent: Intent) {
                    error("no dialer")
                }
            }

        assertFalse(placeCall(failing, "123"))
    }

    @Test
    fun `open dialer starts a dial intent`() {
        openDialer(application, "123")

        val intent = shadowOf(application).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, intent.action)
        assertEquals("tel:123", intent.data.toString())
    }

    @Test
    fun `call without permission asks the caller instead of calling`() {
        shadowOf(application).denyPermissions(Manifest.permission.CALL_PHONE)
        var requested: String? = null

        tryPlaceCall(application, "123") { requested = it }

        assertEquals("123", requested)
        assertNull(shadowOf(application).nextStartedActivity)
    }

    @Test
    fun `call with permission goes straight to the call intent`() {
        shadowOf(application).grantPermissions(Manifest.permission.CALL_PHONE)
        var requested: String? = null

        tryPlaceCall(application, "123") { requested = it }

        assertNull(requested)
        assertEquals(Intent.ACTION_CALL, shadowOf(application).nextStartedActivity.action)
    }

    @Test
    fun `permission result without a pending number does nothing`() {
        onCallPermissionResult(application, isGranted = false, phone = null)

        assertNull(shadowOf(application).nextStartedActivity)
    }

    @Test
    fun `denied permission falls back to the dialer`() {
        onCallPermissionResult(application, isGranted = false, phone = "123")

        assertEquals(Intent.ACTION_DIAL, shadowOf(application).nextStartedActivity.action)
    }

    @Test
    fun `granted permission places the call`() {
        onCallPermissionResult(application, isGranted = true, phone = "123")

        assertEquals(Intent.ACTION_CALL, shadowOf(application).nextStartedActivity.action)
    }
}
