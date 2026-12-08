package com.m4isper.contactsapp.presentation.reminders

import com.m4isper.contactsapp.domain.reminders.OccasionKind
import com.m4isper.contactsapp.domain.reminders.UpcomingOccasion
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Строки уведомления: показываем ближайшие, остальные считаем, а не теряем молча. */
class ReminderDigestTest {
    @Test
    fun `keeps every occasion when the list fits`() {
        val digest = reminderDigest(occasions(3), limit = 5)

        assertEquals(listOf(1L, 2L, 3L), digest.shown.map { it.contactId })
        assertEquals(0, digest.hidden)
    }

    @Test
    fun `keeps the nearest occasions and counts the rest`() {
        val digest = reminderDigest(occasions(24), limit = 5)

        assertEquals(listOf(1L, 2L, 3L, 4L, 5L), digest.shown.map { it.contactId })
        assertEquals(19, digest.hidden)
    }

    @Test
    fun `empty list has nothing hidden`() {
        val digest = reminderDigest(emptyList(), limit = 5)

        assertEquals(0, digest.shown.size)
        assertEquals(0, digest.hidden)
    }

    @Test
    fun `zero limit counts every occasion as hidden`() {
        val digest = reminderDigest(occasions(2), limit = 0)

        assertEquals(0, digest.shown.size)
        assertEquals(2, digest.hidden)
    }

    private fun occasions(count: Int): List<UpcomingOccasion> =
        (1..count).map { index ->
            UpcomingOccasion(
                contactId = index.toLong(),
                contactName = "Контакт $index",
                kind = OccasionKind.BIRTHDAY,
                date = LocalDate.of(2026, 12, 8).plusDays(index.toLong()),
                daysLeft = index,
            )
        }
}
