package com.m4isper.contactsapp.presentation.reminders

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.reminders.OccasionKind
import com.m4isper.contactsapp.domain.reminders.UpcomingOccasion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Уведомление напоминания: кнопки звонка и SMS только когда у контакта есть номер. */
@RunWith(AndroidJUnit4::class)
class ReminderNotificationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun occasion() =
        UpcomingOccasion(
            contactId = 17,
            contactName = "Борис Волков",
            kind = OccasionKind.BIRTHDAY,
            date = LocalDate.now().plusDays(3),
            daysLeft = 3,
        )

    @Test
    fun addsCallAndMessageForTheNearestOccasion() {
        val notification =
            buildReminderNotification(
                context = context,
                upcoming = listOf(occasion()),
                phone = "+7 921 000-00-03",
            )
        assertEquals(2, notification.actions.size)
        assertEquals(context.getString(R.string.reminders_action_call), notification.actions[0].title)
        assertEquals(context.getString(R.string.reminders_action_message), notification.actions[1].title)
    }

    @Test
    fun keepsOnlyTheCardTapWithoutPhone() {
        val notification =
            buildReminderNotification(
                context = context,
                upcoming = listOf(occasion()),
                phone = null,
            )
        assertTrue(notification.actions.isNullOrEmpty())
    }
}
