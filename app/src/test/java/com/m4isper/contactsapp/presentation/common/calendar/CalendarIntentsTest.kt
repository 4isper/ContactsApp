package com.m4isper.contactsapp.presentation.common.calendar

import android.app.Application
import android.content.Intent
import android.provider.CalendarContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Событие в календаре: целый день с названием и границами на 9:00 локального времени. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CalendarIntentsTest {
    private val date = LocalDate.of(2026, 5, 4)

    @Test
    fun `event intent carries title dates and all day flag`() {
        val intent = buildCalendarEventIntent("День рождения Анны", date)
        val start =
            date
                .atTime(LocalTime.of(9, 0))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

        assertEquals(Intent.ACTION_INSERT, intent.action)
        assertEquals(CalendarContract.Events.CONTENT_URI, intent.data)
        assertEquals("День рождения Анны", intent.getStringExtra(CalendarContract.Events.TITLE))
        assertEquals(start, intent.getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, -1))
        assertEquals(start + 60 * 60 * 1000, intent.getLongExtra(CalendarContract.EXTRA_EVENT_END_TIME, -1))
        assertTrue(intent.getBooleanExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false))
    }

    @Test
    fun `open calendar event starts the insert intent`() {
        val application: Application = RuntimeEnvironment.getApplication()

        openCalendarEvent(application, "День рождения", date)

        val started = shadowOf(application).nextStartedActivity
        assertEquals(Intent.ACTION_INSERT, started.action)
        assertEquals("День рождения", started.getStringExtra(CalendarContract.Events.TITLE))
    }
}
