package com.m4isper.contactsapp.presentation.contacts.components

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Текст озвучки смены режима выделения: вход с числом, выход без него. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SelectionAnnouncementTextTest {
    private val resources
        get() = RuntimeEnvironment.getApplication().resources

    @Test
    fun enteringSpeaksSingleSelection() {
        assertEquals(
            "Selection mode, 1 contact selected",
            selectionAnnouncementText(resources, inSelectionMode = true, count = 1),
        )
    }

    @Test
    fun enteringSpeaksPluralSelection() {
        assertEquals(
            "Selection mode, 3 contacts selected",
            selectionAnnouncementText(resources, inSelectionMode = true, count = 3),
        )
    }

    @Test
    fun exitingSpeaksModeEnd() {
        assertEquals(
            "Selection mode exited",
            selectionAnnouncementText(resources, inSelectionMode = false, count = 0),
        )
    }
}
