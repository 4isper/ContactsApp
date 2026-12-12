package com.m4isper.contactsapp.presentation.contacts.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroupsSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val groups =
        listOf(
            ContactGroup(id = 1, title = "Друзья"),
            ContactGroup(id = 2, title = "Работа"),
            ContactGroup(id = 3, title = "Семья"),
        )

    private var selectedId: Long? = -1
    private var dismissed = false

    private fun setSheet(
        selected: ContactGroup? = null,
        groups: List<ContactGroup> = this.groups,
    ) {
        compose.setContent {
            GroupsSheet(
                groups = groups,
                selectedGroup = selected,
                onGroupSelected = { selectedId = it },
                onCreateGroupClick = {},
                onManageGroupsClick = {},
                onDismiss = { dismissed = true },
            )
        }
    }

    @Test
    fun showsEveryGroupPlusAllContacts() {
        setSheet()

        compose.onNodeWithTag("sheet_group_all").assertIsDisplayed()
        compose.onNodeWithText("Друзья").assertIsDisplayed()
        compose.onNodeWithText("Работа").assertIsDisplayed()
        compose.onNodeWithText("Семья").assertIsDisplayed()
    }

    @Test
    fun currentGroupIsMarkedAsSelected() {
        setSheet(selected = groups[1])

        compose.onNodeWithTag("sheet_group_2").assertIsSelected()
    }

    @Test
    fun searchNarrowsTheList() {
        setSheet()

        compose.onNodeWithTag("groups_search_field").performTextInput("раб")

        compose.onNodeWithText("Работа").assertIsDisplayed()
        compose.onNodeWithText("Друзья").assertDoesNotExist()
    }

    @Test
    fun tappingGroupClosesSheetAndReportsSelection() {
        setSheet()

        compose.onNodeWithText("Семья").performClick()

        assertEquals(3L, selectedId)
        assertEquals(true, dismissed)
    }
}
