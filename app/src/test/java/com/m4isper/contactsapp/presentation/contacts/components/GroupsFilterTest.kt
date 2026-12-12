package com.m4isper.contactsapp.presentation.contacts.components

import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupsFilterTest {
    private val groups =
        listOf(
            ContactGroup(id = 1, title = "Друзья"),
            ContactGroup(id = 2, title = "Работа"),
            ContactGroup(id = 3, title = "Work mobile"),
            ContactGroup(id = 4, title = "Семья"),
        )

    @Test
    fun emptyQueryKeepsEveryGroup() {
        assertEquals(groups, filterGroups(groups, ""))
        assertEquals(groups, filterGroups(groups, "   "))
    }

    @Test
    fun queryMatchesCaseInsensitive() {
        assertEquals(listOf(groups[1]), filterGroups(groups, "работ"))
        assertEquals(listOf(groups[2]), filterGroups(groups, "WORK"))
    }

    @Test
    fun queryMatchesInsideTheTitle() {
        assertEquals(listOf(groups[2]), filterGroups(groups, "mobile"))
    }

    @Test
    fun unmatchedQueryReturnsEmptyList() {
        assertEquals(emptyList<ContactGroup>(), filterGroups(groups, "отдых"))
    }

    @Test
    fun queryIsNormalizedBeforeMatching() {
        // NFKC + trim: лишние пробелы и регистр не мешают найти группу.
        assertEquals(listOf(groups[1]), filterGroups(groups, "  РАБОТА  "))
    }
}
