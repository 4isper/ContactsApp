package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.share.openEmail
import com.m4isper.contactsapp.presentation.common.share.openWebsite
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Сторонние библиотеки и их лицензии: без сети и без сторонних экранов. */
private val LICENSES =
    listOf(
        "Kotlin, Coroutines, Serialization" to "Apache License 2.0",
        "AndroidX and Jetpack Compose" to "Apache License 2.0",
        "Metro" to "Apache License 2.0",
        "Coil" to "Apache License 2.0",
        "ZXing" to "Apache License 2.0",
    )

/** Адрес разработчика: одна точка правды для строки «написать». */
private const val DEVELOPER_EMAIL = "m4isper@gmail.com"

/** Полная политика конфиденциальности — та же, что в описании магазина. */
private const val PRIVACY_URL = "https://4isper.github.io/contactsapp-privacy/"

/** Хост в подписи строки: сразу видно, что откроется браузер, а не экран приложения. */
private const val PRIVACY_HOST = "4isper.github.io"

/** Лицензия самого приложения: название не переводят, оно юридическое. */
private const val APP_LICENSE = "Apache License 2.0"

/** Правообладатель: та же строка, что в NOTICE в корне репозитория. */
private const val COPYRIGHT = "© 2026 4isper"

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
    onShowLicenses: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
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
            onClick = onShowLicenses,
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
}

/** Лист с лицензиями: прокручивается на крупном шрифте, закрывается явно. */
@Composable
internal fun LicensesSheet(onDismiss: () -> Unit) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    // Текст лицензии лежит в assets, а не открывается ссылкой: приложение
    // обещает не ходить в сеть, и полный текст должен читаться офлайн.
    val licenseText by
        produceState(initialValue = "") {
            value =
                withContext(Dispatchers.IO) {
                    runCatching {
                        context.assets
                            .open(LICENSE_ASSET)
                            .bufferedReader()
                            .use { it.readText() }
                    }.getOrDefault("")
                }
        }
    AppBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("settings_licenses_sheet"),
    ) {
        Text(
            text = stringResource(R.string.settings_licenses),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.settings_licenses_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = spacing.xs),
        )
        Column(
            modifier =
                Modifier
                    .padding(top = spacing.s)
                    // weight(fill = false): длинный текст лицензии прокручивается,
                    // но не выдавливает кнопку «Закрыть» за пределы листа.
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
        ) {
            LICENSES.forEach { (name, license) ->
                Column(modifier = Modifier.padding(vertical = spacing.xs)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = license,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = spacing.s),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag("settings_app_license_name"),
            )
            Text(
                text = APP_LICENSE,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = COPYRIGHT,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (licenseText.isNotEmpty()) {
                Text(
                    text = licenseText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier
                            .padding(top = spacing.s)
                            .testTag("settings_app_license_text"),
                )
            }
        }
        TextButton(
            onClick = onDismiss,
            modifier =
                Modifier
                    .align(Alignment.End)
                    .testTag("settings_licenses_close"),
        ) {
            Text(stringResource(R.string.action_close))
        }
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
