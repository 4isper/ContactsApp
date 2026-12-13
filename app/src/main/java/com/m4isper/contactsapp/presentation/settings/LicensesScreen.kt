package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.ui.adaptive.ReadingColumn
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Сторонние библиотеки и их лицензии: без сети и без сторонних экранов. */
internal val LICENSES =
    listOf(
        "Kotlin, Coroutines, Serialization" to "Apache License 2.0",
        "AndroidX and Jetpack Compose" to "Apache License 2.0",
        "Metro" to "Apache License 2.0",
        "Coil" to "Apache License 2.0",
        "ZXing" to "Apache License 2.0",
    )

/** Лицензия самого приложения: название не переводят, оно юридическое. */
internal const val APP_LICENSE = "Apache License 2.0"

/** Правообладатель: та же строка, что в NOTICE в корне репозитория. */
internal const val COPYRIGHT = "© 2026 4isper"

/** Файл лицензии в assets: копия корневого LICENSE, чтобы текст читался офлайн. */
private const val LICENSE_ASSET = "LICENSE.txt"

/**
 * Лицензии отдельным экраном, а не листом: это документ на две сотни строк,
 * его читают, а не проглядывают. Экран даёт топбар с возвратом, системный back
 * и читаемую колонку на широком окне — как у остальных подразделов настроек.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LicensesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_licenses)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("licenses_back_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        ReadingColumn(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = spacing.m)
                        .testTag("licenses_screen"),
            ) {
                // Сначала предмет страницы: под какой лицензией выпущено само приложение.
                SettingsSection(title = stringResource(R.string.app_name)) {
                    Column(modifier = Modifier.padding(horizontal = spacing.m, vertical = spacing.xs)) {
                        Text(
                            text = APP_LICENSE,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.testTag("licenses_app_license"),
                        )
                        Text(
                            text = COPYRIGHT,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                SettingsSection(title = stringResource(R.string.settings_licenses_note)) {
                    LICENSES.forEach { (name, license) ->
                        Column(modifier = Modifier.padding(horizontal = spacing.m, vertical = spacing.xs)) {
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
                }
                SettingsSection(title = "Apache License, Version 2.0") {
                    if (licenseText.isNotEmpty()) {
                        // Текст можно выделить и скопировать: лицензию и её шаблон
                        // уведомления люди переносят в свои проекты.
                        SelectionContainer {
                            Text(
                                text = licenseText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier =
                                    Modifier
                                        .padding(horizontal = spacing.m, vertical = spacing.xs)
                                        .testTag("licenses_full_text"),
                            )
                        }
                    }
                }
            }
        }
    }
}
