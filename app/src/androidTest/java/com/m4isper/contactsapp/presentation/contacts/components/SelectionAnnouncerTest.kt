package com.m4isper.contactsapp.presentation.contacts.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Озвучка смены режима выделения идёт через live-region узел, а не императивно. */
@RunWith(AndroidJUnit4::class)
class SelectionAnnouncerTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun announcerExposesPoliteLiveRegion() {
        compose.setContent {
            SelectionAnnouncer("Selection mode, 1 contact selected")
        }

        val node = compose.onNodeWithTag("selection_announcer")
        node.assertExists()
        val config = node.fetchSemanticsNode().config
        assertEquals(
            "Selection mode, 1 contact selected",
            config[SemanticsProperties.Text].single().text,
        )
        assertEquals(LiveRegionMode.Polite, config[SemanticsProperties.LiveRegion])
    }

    @Test
    fun announcerTextFollowsState() {
        var message by mutableStateOf("Selection mode, 1 contact selected")
        compose.setContent {
            SelectionAnnouncer(message)
        }

        compose.onNodeWithTag("selection_announcer").assertIsDisplayed()
        message = "Selection mode exited"
        compose.waitForIdle()

        val text =
            compose
                .onNodeWithTag("selection_announcer")
                .fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .single()
                .text
        assertEquals("Selection mode exited", text)
    }
}
