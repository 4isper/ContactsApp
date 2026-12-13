package com.m4isper.contactsapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppMenuItemTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectableItemAnnouncesSelection() {
        compose.setContent {
            MaterialTheme {
                Column {
                    AppMenuItem(text = "Mobile", onClick = {}, selected = true, selectable = true)
                    AppMenuItem(text = "Home", onClick = {}, selected = false, selectable = true)
                }
            }
        }

        compose.onNodeWithText("Mobile").assertIsSelected().assertHasClickAction()
        compose.onNodeWithText("Home").assertIsNotSelected()
    }

    @Test
    fun selectableItemKeepsItsTestTag() {
        var clicked = false
        compose.setContent {
            MaterialTheme {
                AppMenuItem(
                    text = "Mobile",
                    onClick = { clicked = true },
                    selected = true,
                    selectable = true,
                    modifier = Modifier.testTag("kind_mobile"),
                )
            }
        }

        compose.onNodeWithTag("kind_mobile").assertIsSelected().performClick()

        assertEquals(true, clicked)
    }

    @Test
    fun supportingTextStaysReadableInSelectableItem() {
        compose.setContent {
            MaterialTheme {
                AppMenuItem(
                    text = "Local",
                    subtitle = "Stored on this device",
                    onClick = {},
                    selected = true,
                    selectable = true,
                )
            }
        }

        compose.onNodeWithText("Local").assertIsSelected()
        compose.onNodeWithText("Stored on this device").assertExists()
    }

    @Test
    fun itemWithoutIconStartsOnTheSameVerticalAsItemWithIcon() {
        compose.setContent {
            MaterialTheme {
                Column {
                    AppMenuItem(text = "Call", onClick = {}, icon = Icons.Filled.Call)
                    AppMenuItem(text = "Copy email", onClick = {})
                }
            }
        }

        val withIcon = compose.onNodeWithText("Call").getBoundsInRoot().left
        val withoutIcon = compose.onNodeWithText("Copy email").getBoundsInRoot().left

        // Пункт без иконки не должен начинать текст левее: слот иконки занят всегда.
        assertEquals(withIcon.value, withoutIcon.value, 0.5f)
    }

    @Test
    fun actionItemKeepsItsTestTag() {
        compose.setContent {
            MaterialTheme {
                AppMenuItem(
                    text = "Delete",
                    onClick = {},
                    destructive = true,
                    modifier = Modifier.testTag("delete_item"),
                )
            }
        }

        compose.onNodeWithTag("delete_item").assertHasClickAction()
    }
}
