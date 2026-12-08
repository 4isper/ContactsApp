package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.di.AppGraph
import com.m4isper.contactsapp.ui.adaptive.ReadingColumn
import com.m4isper.contactsapp.ui.components.ContactAvatar
import com.m4isper.contactsapp.ui.theme.ContactsAppTheme
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import com.m4isper.contactsapp.ui.theme.isDark
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Экран настройки виджета системный, поэтому тему и язык берём из приложения,
 * а не из устройства: иначе из виджета открывается чужое оформление.
 */
internal fun ComponentActivity.setWidgetConfigContent(
    graph: AppGraph?,
    content: @Composable () -> Unit,
) {
    lifecycleScope.launch {
        val settings = graph?.observeSettings()?.first()
        setContent {
            ContactsAppTheme(
                darkTheme = settings?.themeMode?.isDark() ?: isSystemInDarkTheme(),
                dynamicColor = settings?.dynamicColor ?: true,
            ) {
                content()
            }
        }
    }
}

/**
 * Жив ли экземпляр, для которого открыли настройку: пока экран поднимался,
 * виджет могли удалить с главного экрана, и тогда настраивать нечего.
 */
internal fun Context.hasAppWidget(appWidgetId: Int): Boolean =
    appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID &&
        AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId) != null

/**
 * Общий каркас трёх экранов настройки: читаемая колонка, шапка с возвратом
 * и подтверждением, содержимое под ней. Так экраны совпадают с редактором
 * контакта и экраном настроек, а не выглядят отдельным приложением.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetConfigScaffold(
    title: String,
    confirmEnabled: Boolean,
    confirmTestTag: String,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = LocalSpacing.current
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("widget_config_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onConfirm,
                        enabled = confirmEnabled,
                        modifier = Modifier.testTag(confirmTestTag),
                    ) {
                        Text(stringResource(R.string.widget_config_confirm))
                    }
                },
            )
        },
    ) { innerPadding ->
        // Края окна уже учтены в innerPadding: клавиатура добавляет только остаток,
        // иначе пустое состояние и кнопки уезжали бы под неё.
        ReadingColumn(
            modifier =
                Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .imePadding()
                        .padding(horizontal = spacing.m),
                content = content,
            )
        }
    }
}

/**
 * Строка выбора в пикере: та же карточка, что в списках приложения, — выбранная
 * получает тональную заливку. Подзаголовок отличает тёзок (номер, число участников),
 * подпись — владельца (аккаунт).
 */
@Composable
internal fun WidgetOptionRow(
    title: String,
    selected: Boolean,
    testTag: String,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    footnote: String? = null,
    avatarName: String? = null,
    multiple: Boolean = false,
    enabled: Boolean = true,
) {
    val spacing = LocalSpacing.current
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    val subtitleColor =
        if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    val selection =
        if (multiple) {
            Modifier.toggleable(
                value = selected,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onSelect() },
            )
        } else {
            Modifier.selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onSelect,
            )
        }
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier =
            modifier
                .fillMaxWidth()
                .testTag(testTag)
                .then(selection),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .heightIn(min = spacing.xxl + spacing.xl)
                    .padding(horizontal = spacing.m, vertical = spacing.xs),
        ) {
            if (avatarName != null) {
                ContactAvatar(
                    name = avatarName,
                    photoUri = null,
                    size = spacing.avatarList,
                    textStyle = MaterialTheme.typography.titleMedium,
                )
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(start = if (avatarName != null) spacing.m else 0.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (footnote != null) {
                    Text(
                        text = footnote,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (multiple) {
                Checkbox(checked = selected, onCheckedChange = null, enabled = enabled)
            } else {
                RadioButton(selected = selected, onClick = null, enabled = enabled)
            }
        }
    }
}
