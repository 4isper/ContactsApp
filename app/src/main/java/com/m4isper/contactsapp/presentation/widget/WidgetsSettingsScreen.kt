package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.settings.SettingsActionRow
import com.m4isper.contactsapp.presentation.settings.SettingsSection
import com.m4isper.contactsapp.ui.adaptive.ReadingColumn
import com.m4isper.contactsapp.ui.theme.LocalSpacing

/**
 * Экран виджетов: одна строка на виджет вместо пяти в общих настройках.
 * Повторяет устройство настроек — читаемая колонка и карточка секции,
 * чтобы экран не выпадал из системы приложения.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetsSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val spacing = LocalSpacing.current
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_widget_section)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("widgets_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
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
                        .padding(vertical = spacing.s),
            ) {
                SettingsSection(title = stringResource(R.string.settings_widgets_add_section)) {
                    SettingsActionRow(
                        icon = Icons.Filled.Favorite,
                        title = stringResource(R.string.settings_add_widget),
                        onClick = { requestPinnedWidget(context, ContactsWidgetProvider::class.java) },
                        testTag = "add_widget_row",
                    )
                    SettingsActionRow(
                        icon = Icons.Filled.Cake,
                        title = stringResource(R.string.settings_add_birthdays_widget),
                        onClick = { requestPinnedWidget(context, BirthdaysWidgetProvider::class.java) },
                        testTag = "add_birthdays_widget_row",
                    )
                    SettingsActionRow(
                        icon = Icons.Filled.Groups,
                        title = stringResource(R.string.settings_add_group_widget),
                        onClick = { requestPinnedWidget(context, GroupWidgetProvider::class.java) },
                        testTag = "add_group_widget_row",
                    )
                    SettingsActionRow(
                        icon = Icons.Filled.Person,
                        title = stringResource(R.string.settings_add_contact_widget),
                        onClick = { requestPinnedWidget(context, ContactCardWidgetProvider::class.java) },
                        testTag = "add_contact_widget_row",
                    )
                    SettingsActionRow(
                        icon = Icons.Filled.Dialpad,
                        title = stringResource(R.string.settings_add_quick_dial_widget),
                        onClick = { requestPinnedWidget(context, QuickDialWidgetProvider::class.java) },
                        testTag = "add_quick_dial_widget_row",
                    )
                }
            }
        }
    }
}

/**
 * Системный диалог «добавить виджет на главный экран»: поддерживается не всеми лончерами.
 *
 * Экран настройки отсюда не открыть: диалог показывает лончер поверх главного экрана,
 * приложение уходит в фон, и запуск активности по колбэку пина система отменяет как
 * фоновый. Поэтому виджет с настройкой появляется с подсказкой «выберите …» — она
 * и ведёт в конфигурацию по нажатию.
 */
private fun requestPinnedWidget(
    context: Context,
    provider: Class<out AppWidgetProvider>,
) {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return
    manager.requestPinAppWidget(ComponentName(context, provider), null, null)
}
