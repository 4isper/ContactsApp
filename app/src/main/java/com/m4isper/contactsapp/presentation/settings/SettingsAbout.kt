package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.share.openEmail
import com.m4isper.contactsapp.presentation.common.share.openWebsite
import com.m4isper.contactsapp.ui.theme.LocalSpacing

/** Адрес разработчика: одна точка правды для строки «написать». */
private const val DEVELOPER_EMAIL = "m4isper@gmail.com"

/** Полная политика конфиденциальности — та же, что в описании магазина. */
private const val PRIVACY_URL = "https://4isper.github.io/contactsapp-privacy/"

/** Хост в подписи строки: сразу видно, что откроется браузер, а не экран приложения. */
private const val PRIVACY_HOST = "4isper.github.io"

/** Исходники: лицензия даёт на них право, так что ссылка должна быть под рукой. */
private const val REPOSITORY_URL = "https://github.com/4isper/ContactsApp"

/** Хост и путь без схемы — подпись строки, она читается как адрес. */
private const val REPOSITORY_LABEL = "github.com/4isper/ContactsApp"

/** Файл лицензии в assets: копия корневого LICENSE, чтобы текст читался офлайн. */
private const val LICENSE_ASSET = "LICENSE.txt"

/** О программе: версия, связь с разработчиком, политика, лицензии и напоминание. */
@Composable
internal fun SettingsAboutSection(
    version: String,
    onLicensesClicked: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    // Лист поддержки — состояние экрана, а не навигация: поворот не должен его терять.
    var supportSheetVisible by rememberSaveable { mutableStateOf(false) }
    SettingsSection(title = stringResource(R.string.settings_about)) {
        SettingsInfo(
            label = stringResource(R.string.settings_version, version),
            testTag = "app_version",
        )
        // Подпись называет действие, адрес — куда писать: адрес не требует перевода.
        SettingsActionRow(
            icon = Icons.Filled.MailOutline,
            title = stringResource(R.string.settings_contact_developer),
            subtitle = DEVELOPER_EMAIL,
            onClick = { openEmail(context, DEVELOPER_EMAIL) },
            testTag = "settings_contact_developer",
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
        )
        SettingsActionRow(
            icon = Icons.Filled.PrivacyTip,
            title = stringResource(R.string.settings_privacy_policy),
            subtitle = PRIVACY_HOST,
            onClick = { openWebsite(context, PRIVACY_URL) },
            testTag = "settings_privacy_policy",
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
        )
        Text(
            text = stringResource(R.string.settings_privacy_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
                Modifier
                    .padding(horizontal = spacing.m, vertical = spacing.xs)
                    .testTag("app_privacy_note"),
        )
        SettingsNavigationRow(
            icon = Icons.Filled.Description,
            title = stringResource(R.string.settings_licenses),
            onClick = onLicensesClicked,
            testTag = "settings_licenses",
        )
        SettingsActionRow(
            icon = Icons.Filled.Code,
            title = stringResource(R.string.settings_source_code),
            subtitle = REPOSITORY_LABEL,
            onClick = { openWebsite(context, REPOSITORY_URL) },
            testTag = "settings_source_code",
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
        )
        // Поддержка: одна строка на всю секцию, выбор площадки — в листе.
        // Шеврон по умолчанию: строка не уводит в браузер, а открывает лист.
        SettingsActionRow(
            icon = Icons.Filled.FavoriteBorder,
            title = stringResource(R.string.settings_support_developer),
            onClick = { supportSheetVisible = true },
            testTag = "settings_support_developer",
        )
        // Подпись секции: в приложении без сети лицензия должна быть видна и здесь.
        Text(
            text = "$COPYRIGHT · $APP_LICENSE",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
                Modifier
                    .padding(horizontal = spacing.m, vertical = spacing.xs)
                    .testTag("app_copyright"),
        )
    }
    if (supportSheetVisible) {
        SupportSheet(onDismiss = { supportSheetVisible = false })
    }
}

@Composable
internal fun SettingsInfo(
    label: String,
    testTag: String,
) {
    val spacing = LocalSpacing.current
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.m, vertical = spacing.xs)
                .testTag(testTag),
    )
}
