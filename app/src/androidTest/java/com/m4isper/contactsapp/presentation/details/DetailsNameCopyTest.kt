package com.m4isper.contactsapp.presentation.details

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.domain.model.contact.NameParts
import com.m4isper.contactsapp.domain.model.settings.NameOrder
import com.m4isper.contactsapp.ui.components.LocalNameOrder
import com.m4isper.contactsapp.ui.theme.ContactsAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Долгое нажатие на имя в шапке: в буфер уходит ровно то имя, которое видно на экране. */
@RunWith(AndroidJUnit4::class)
class DetailsNameCopyTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun longPressOnNameCopiesIt() {
        var copied: String? = null
        setDetails(ContactDetails(contactId = 1, name = "Anna Ivanova")) { copied = it }

        compose.onNodeWithTag("hero_name").performTouchInput { longClick() }

        assertEquals("Anna Ivanova", copied)
    }

    @Test
    fun copiesNameInTheSelectedOrder() {
        var copied: String? = null
        setDetails(
            details =
                ContactDetails(
                    contactId = 1,
                    name = "Anna Ivanova",
                    nameParts = NameParts(given = "Anna", family = "Ivanova"),
                ),
            order = NameOrder.FAMILY_FIRST,
        ) { copied = it }

        compose.onNodeWithTag("hero_name").performTouchInput { longClick() }

        assertEquals("Ivanova Anna", copied)
    }

    private fun setDetails(
        details: ContactDetails,
        order: NameOrder = NameOrder.SYSTEM,
        onCopy: (String) -> Unit,
    ) {
        compose.setContent {
            ContactsAppTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalNameOrder provides order) {
                    DetailsContent(
                        details = details,
                        isFavorite = false,
                        listState = rememberLazyListState(),
                        onCallClick = {},
                        onSmsClick = {},
                        onEmailClick = {},
                        onCopyClick = onCopy,
                        onPhotoClick = {},
                        onToggleFavorite = {},
                        onHeroNameBottom = {},
                    )
                }
            }
        }
    }
}
