package com.m4isper.contactsapp.domain.model.group

import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GroupLayoutTest {
    private val family = ContactGroup(id = 1, title = "Семья")
    private val work = ContactGroup(id = 2, title = "Работа")
    private val friends = ContactGroup(id = 3, title = "Друзья")

    private fun key(group: ContactGroup): String = group.styleKey()

    @Test
    fun emptyLayoutKeepsSourceOrder() {
        val groups = listOf(family, work, friends)

        assertEquals(groups, groups.applyLayout(GroupLayout()))
    }

    @Test
    fun savedOrderWins() {
        val groups = listOf(family, work, friends)
        val layout = GroupLayout(order = listOf(key(friends), key(family), key(work)))

        assertEquals(listOf(friends, family, work), groups.applyLayout(layout))
    }

    @Test
    fun unknownKeysStayAtTheEndInSourceOrder() {
        val groups = listOf(family, work, friends)
        val layout = GroupLayout(order = listOf(key(friends)))

        assertEquals(listOf(friends, family, work), groups.applyLayout(layout))
    }

    @Test
    fun removedGroupsDoNotShiftTheRest() {
        val groups = listOf(family, work)
        val layout = GroupLayout(order = listOf("||удалённая", key(work), key(family)))

        assertEquals(listOf(work, family), groups.applyLayout(layout))
    }

    @Test
    fun pinnedGroupsGoFirstInLayoutOrder() {
        val groups = listOf(family, work, friends)
        val layout =
            GroupLayout(
                order = listOf(key(family), key(work), key(friends)),
                pinned = setOf(key(friends)),
            )

        assertEquals(listOf(friends, family, work), groups.applyLayout(layout))
    }

    @Test
    fun keysAreCaseAndSpaceInsensitive() {
        val groups = listOf(family)
        val layout = GroupLayout(order = listOf("||  СЕМЬЯ  "))

        assertEquals(listOf(family), groups.applyLayout(layout))
    }
}
