package com.m4isper.contactsapp.domain.contacts

import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.domain.model.contact.NameParts
import com.m4isper.contactsapp.domain.model.settings.ContactSortOrder
import com.m4isper.contactsapp.domain.model.settings.NameOrder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

private fun contact(
    id: Long = 1,
    name: String,
    given: String = "",
    family: String = "",
    middle: String = "",
    prefix: String = "",
    suffix: String = "",
): ContactDetails {
    val parts = NameParts(given = given, family = family, middle = middle, prefix = prefix, suffix = suffix)
    return ContactDetails(
        contactId = id,
        name = name,
        nameParts = parts.takeUnless { it.isEmpty },
    )
}

class ContactNameFormatTest {
    @Test
    fun `system order keeps the provider name untouched`() {
        val person = contact(name = "Иван Петров", given = "Иван", family = "Петров")

        assertEquals("Иван Петров", person.displayName(NameOrder.SYSTEM))
    }

    @Test
    fun `family first puts family before given`() {
        val person = contact(name = "Иван Петров", given = "Иван", family = "Петров")

        assertEquals("Петров Иван", person.displayName(NameOrder.FAMILY_FIRST))
    }

    @Test
    fun `given first composes the provider order from structured parts`() {
        val person = contact(name = "Петров Иван", given = "Иван", family = "Петров")

        assertEquals("Иван Петров", person.displayName(NameOrder.GIVEN_FIRST))
    }

    @Test
    fun `middle name follows the given name in both orders`() {
        val person =
            contact(
                name = "Иван Петрович Петров",
                given = "Иван",
                middle = "Петрович",
                family = "Петров",
            )

        assertEquals("Иван Петрович Петров", person.displayName(NameOrder.GIVEN_FIRST))
        assertEquals("Петров Иван Петрович", person.displayName(NameOrder.FAMILY_FIRST))
    }

    @Test
    fun `prefix stays in front and suffix stays at the end`() {
        val person =
            contact(
                name = "Dr. Ivan Petrov Jr.",
                given = "Ivan",
                family = "Petrov",
                prefix = "Dr.",
                suffix = "Jr.",
            )

        assertEquals("Dr. Ivan Petrov Jr.", person.displayName(NameOrder.GIVEN_FIRST))
        assertEquals("Dr. Petrov Ivan Jr.", person.displayName(NameOrder.FAMILY_FIRST))
    }

    @Test
    fun `missing structured name falls back to the provider name`() {
        val company = contact(name = "ACME")

        assertEquals("ACME", company.displayName(NameOrder.FAMILY_FIRST))
        assertEquals("ACME", company.displayName(NameOrder.GIVEN_FIRST))
    }

    @Test
    fun `single structured part is used as is`() {
        val familyOnly = contact(name = "Петров", family = "Петров")

        assertEquals("Петров", familyOnly.displayName(NameOrder.FAMILY_FIRST))
    }

    @Test
    fun `name sort follows the displayed order so the letter sections match`() {
        val contacts =
            listOf(
                contact(id = 1, name = "Иван Петров", given = "Иван", family = "Петров"),
                contact(id = 2, name = "Иван Соколов", given = "Иван", family = "Соколов"),
            )

        val grouped =
            groupContactsByFirstLetter(
                contacts = contacts,
                sortOrder = ContactSortOrder.BY_NAME,
                nameOrder = NameOrder.FAMILY_FIRST,
            )

        assertEquals(listOf('П', 'С'), grouped.keys.toList())
        assertEquals(listOf(1L), grouped.getValue('П').map { it.contactId })
        assertEquals(listOf(2L), grouped.getValue('С').map { it.contactId })
    }

    @Test
    fun `system order keeps the old name grouping`() {
        val contacts =
            listOf(
                contact(id = 1, name = "Иван Петров", given = "Иван", family = "Петров"),
                contact(id = 2, name = "Анна Петрова", given = "Анна", family = "Петрова"),
            )

        val grouped = groupContactsByFirstLetter(contacts, ContactSortOrder.BY_NAME)

        assertEquals(listOf('А', 'И'), grouped.keys.toList())
    }
}
