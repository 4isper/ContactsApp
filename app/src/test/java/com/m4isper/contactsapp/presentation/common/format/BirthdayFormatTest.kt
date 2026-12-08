package com.m4isper.contactsapp.presentation.common.format

import com.m4isper.contactsapp.domain.model.contact.Birthday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * Форматирование даты рождения: с годом — полная дата, без года — только день и месяц.
 * Локаль приходит снаружи, поэтому проверка не зависит от языка устройства.
 */
class BirthdayFormatTest {
    @Test
    fun `birthday with year is formatted as a full date`() {
        assertEquals(
            "May 4, 1990",
            birthdayText(Birthday(day = 4, month = 5, year = 1990), Locale.US),
        )
    }

    @Test
    fun `yearless birthday keeps only day and month`() {
        assertEquals(
            "4 May",
            birthdayText(Birthday(day = 4, month = 5, year = null), Locale.US),
        )
    }

    @Test
    fun `birthday follows the locale passed by the caller`() {
        val russian = birthdayText(Birthday(day = 4, month = 5, year = 1990), Locale.forLanguageTag("ru"))

        assertTrue(russian, russian.contains("1990"))
        assertTrue(russian, russian.contains("мая"))
    }

    @Test
    fun `ltr isolation wraps the value in directional marks`() {
        assertEquals("\u2066+7 921 000-00-03\u2069", "+7 921 000-00-03".ltrIsolated())
    }
}
