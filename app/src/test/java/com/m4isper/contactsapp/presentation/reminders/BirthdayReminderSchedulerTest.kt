package com.m4isper.contactsapp.presentation.reminders

import android.app.AlarmManager
import android.app.Application
import com.m4isper.contactsapp.domain.model.settings.ReminderTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Планировщик ставит разовый будильник на ближайшее выбранное время и умеет его снимать. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BirthdayReminderSchedulerTest {
    private val application: Application get() = RuntimeEnvironment.getApplication()
    private val scheduler get() = BirthdayReminderScheduler(application)

    @Test
    fun `schedule sets a single alarm for the chosen time`() {
        scheduler.schedule(ReminderTime(hour = 9, minute = 30))

        val alarm = alarmManager().scheduledAlarms.single()
        assertEquals(AlarmManager.RTC_WAKEUP, alarm.type)
        assertEquals(0L, alarm.interval)
        assertTrue(alarm.triggerAtTime > System.currentTimeMillis())
    }

    @Test
    fun `cancel removes the scheduled alarm`() {
        scheduler.schedule(ReminderTime(hour = 9, minute = 30))

        scheduler.cancel()

        assertTrue(alarmManager().scheduledAlarms.isEmpty())
    }

    private fun alarmManager() = shadowOf(application.getSystemService(AlarmManager::class.java))
}
