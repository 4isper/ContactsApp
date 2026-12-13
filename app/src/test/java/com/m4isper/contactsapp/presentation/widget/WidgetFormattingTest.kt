package com.m4isper.contactsapp.presentation.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Инициалы для кружков и фильтр пикеров: чистая логика, которую легко проверить. */
class WidgetFormattingTest {
    @Test
    fun initialsTakeFirstLettersOfTwoWords() {
        assertEquals("АК", initialsOf("Анна Каренина"))
        assertEquals("ИП", initialsOf("Иван Петрович Сидоров"))
    }

    @Test
    fun initialsOfOneWordAndLowerCase() {
        assertEquals("Б", initialsOf("Борис"))
        assertEquals("АК", initialsOf("анна каренина"))
    }

    @Test
    fun initialsOfBlankNameAreEmpty() {
        assertTrue(initialsOf("   ").isEmpty())
        assertTrue(initialsOf("").isEmpty())
    }

    @Test
    fun filterKeepsAllForBlankQuery() {
        val contacts = listOf(contact(1, "Paged 1"), contact(2, "Анна"))
        assertEquals(contacts, filterWidgetContacts(contacts, ""))
        assertEquals(contacts, filterWidgetContacts(contacts, "   "))
    }

    @Test
    fun filterMatchesCaseInsensitiveAndTrims() {
        val contacts = listOf(contact(1, "Paged 1"), contact(2, "Paged 2"), contact(3, "Анна"))
        assertEquals(
            listOf(1L, 2L),
            filterWidgetContacts(contacts, " pag ").map { it.contactId },
        )
        assertEquals(
            listOf(3L),
            filterWidgetContacts(contacts, "анн").map { it.contactId },
        )
    }

    @Test
    fun filterDropsNonMatching() {
        assertTrue(filterWidgetContacts(listOf(contact(1, "Анна")), "zzz").isEmpty())
    }

    private fun contact(
        id: Long,
        name: String,
    ) = WidgetContact(contactId = id, name = name, phone = null)
}
