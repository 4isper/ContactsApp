package com.m4isper.contactsapp.presentation.groups

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.m4isper.contactsapp.domain.model.group.GroupColor
import com.m4isper.contactsapp.domain.model.group.GroupIcon
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroupStyleSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private var confirmed = false
    private var dismissed = false

    private fun setSheet(initial: GroupStyle = GroupStyle()) {
        compose.setContent {
            var draft by remember { mutableStateOf(initial) }
            GroupStyleSheet(
                groupTitle = "Друзья",
                draft = draft,
                onDraftChange = { draft = it },
                onConfirm = { confirmed = true },
                onDismiss = { dismissed = true },
            )
        }
    }

    @Test
    fun showsEveryColorAndIconOption() {
        setSheet()

        compose.onNodeWithTag("group_color_blue").assertExists()
        compose.onNodeWithTag("group_color_brown").assertExists()
        compose.onNodeWithTag("group_color_gray").assertExists()
        compose.onNodeWithTag("group_icon_none").assertExists()
        compose.onNodeWithTag("group_icon_label").assertExists()
        compose.onNodeWithTag("group_icon_mail").assertExists()
        compose.onNodeWithTag("group_icon_pet").assertExists()
    }

    @Test
    fun tappingColorOnlyUpdatesTheDraft() {
        setSheet(GroupStyle(color = GroupColor.BLUE))

        compose.onNodeWithTag("group_color_green").performClick()

        compose.onNodeWithTag("group_color_green").assertIsSelected()
        compose.onNodeWithTag("group_color_blue").assertIsNotSelected()
        assertEquals(false, confirmed)
    }

    @Test
    fun tappingIconKeepsTheDraftColor() {
        setSheet(GroupStyle(color = GroupColor.PURPLE))

        compose.onNodeWithTag("group_icon_star").performClick()

        compose.onNodeWithTag("group_icon_star").assertIsSelected()
        compose.onNodeWithTag("group_color_purple").assertIsSelected()
    }

    @Test
    fun doneReportsConfirmation() {
        setSheet()

        compose.onNodeWithTag("group_style_confirm").performClick()

        assertEquals(true, confirmed)
    }

    @Test
    fun cancelDismissesWithoutConfirmation() {
        setSheet()

        compose.onNodeWithTag("group_style_cancel").performClick()

        assertEquals(true, dismissed)
        assertEquals(false, confirmed)
    }

    @Test
    fun resetReturnsToTheDefaultStyle() {
        setSheet(GroupStyle(color = GroupColor.RED, icon = GroupIcon.STAR))

        compose.onNodeWithTag("group_style_reset").performClick()

        compose.onNodeWithTag("group_color_gray").assertIsSelected()
        compose.onNodeWithTag("group_icon_none").assertIsSelected()
    }
}
