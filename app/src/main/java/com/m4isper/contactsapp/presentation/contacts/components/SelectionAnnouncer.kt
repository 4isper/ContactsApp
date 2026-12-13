package com.m4isper.contactsapp.presentation.contacts.components

import android.content.res.Resources
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R

/** Текст озвучки смены режима выделения: вход называет число, выход — факт конца. */
internal fun selectionAnnouncementText(
    resources: Resources,
    inSelectionMode: Boolean,
    count: Int,
): String =
    if (inSelectionMode) {
        resources.getQuantityString(R.plurals.selection_mode_announce, count, count)
    } else {
        resources.getString(R.string.selection_mode_exited)
    }

/**
 * Озвучка для TalkBack через live region: Android 16 устарел императивные
 * объявления, а изменение текста узла сервис озвучивает сам. Узел
 * невидим глазом (1 dp), но остаётся в дереве доступности.
 */
@Composable
internal fun SelectionAnnouncer(
    message: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message,
        maxLines = 1,
        modifier =
            modifier
                .testTag("selection_announcer")
                .semantics { liveRegion = LiveRegionMode.Polite }
                .size(1.dp),
    )
}
