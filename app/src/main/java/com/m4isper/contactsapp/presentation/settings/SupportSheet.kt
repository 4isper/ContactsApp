package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.share.openWebsite
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.theme.LocalSpacing

/** Boosty: разово или по подписке. Прямой адрес доната — человек уже нажал. */
private const val BOOSTY_URL = "https://boosty.to/4isper/donate"

/** DonationAlerts: разовый перевод картой, аккаунт не нужен. */
private const val DONATION_ALERTS_URL = "https://www.donationalerts.com/r/4isper"

/** Названия площадок — бренды, поэтому не переводятся, как и адрес разработчика. */
private const val BOOSTY_NAME = "Boosty"
private const val DONATION_ALERTS_NAME = "DonationAlerts"

/**
 * Поддержка проекта: две площадки, разница между ними — в подписи строки.
 * Лист, а не две строки в «О программе»: иначе одинаковые по смыслу пункты
 * приходится различать чтением подписей, а тон экрана становится просящим.
 */
@Composable
internal fun SupportSheet(onDismiss: () -> Unit) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    AppBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("settings_support_sheet"),
    ) {
        Text(
            text = stringResource(R.string.settings_support_developer),
            style = MaterialTheme.typography.titleLarge,
        )
        Column(modifier = Modifier.padding(top = spacing.s)) {
            SupportLinkRow(
                icon = Icons.Filled.FavoriteBorder,
                title = BOOSTY_NAME,
                subtitle = stringResource(R.string.settings_support_boosty_hint),
                testTag = "settings_support_boosty",
                onClick = {
                    onDismiss()
                    openWebsite(context, BOOSTY_URL)
                },
            )
            SupportLinkRow(
                icon = Icons.Filled.CreditCard,
                title = DONATION_ALERTS_NAME,
                subtitle = stringResource(R.string.settings_support_donationalerts_hint),
                testTag = "settings_support_donationalerts",
                onClick = {
                    onDismiss()
                    openWebsite(context, DONATION_ALERTS_URL)
                },
            )
        }
    }
}

/**
 * Ссылка в листе: та же строка, что и [SettingsActionRow], но без собственных
 * горизонтальных отступов — их уже задаёт [AppBottomSheet]. С ними иконка
 * уезжала бы вправо относительно заголовка листа на `spacing.m`.
 */
@Composable
private fun SupportLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val spacing = LocalSpacing.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(testTag)
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = spacing.xxl + spacing.xl)
                .padding(vertical = spacing.xs),
    ) {
        SettingsLeadingIcon(icon)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(horizontal = spacing.m),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("${testTag}_subtitle"),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
