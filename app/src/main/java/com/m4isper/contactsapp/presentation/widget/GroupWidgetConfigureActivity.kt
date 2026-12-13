package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.lifecycleScope
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.account.contactAccountLabel
import com.m4isper.contactsapp.presentation.groups.GroupItem
import com.m4isper.contactsapp.presentation.groups.groupItems
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import com.m4isper.contactsapp.ui.components.EmptyState
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/**
 * Экран выбора группы для виджета: система запускает его при добавлении
 * экземпляра и ждёт RESULT_OK с его id.
 */
class GroupWidgetConfigureActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        // Язык приложения, а не системы: экран открывается из виджета.
        super.attachBaseContext(newBase.withAppLanguage())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId =
            intent
                ?.extras
                ?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (!hasAppWidget(appWidgetId)) {
            // Экземпляр могли удалить, пока экран открывался.
            cancel()
            return
        }
        val graph = (application as? ContactsApp)?.appGraph
        setWidgetConfigContent(graph) {
            var items by remember { mutableStateOf<List<GroupItem>>(emptyList()) }
            var selected by remember { mutableStateOf<Long?>(null) }
            LaunchedEffect(Unit) {
                // Счётчик участников и аккаунт отличают одноимённые группы друг от друга.
                items =
                    groupItems(
                        groups = graph?.getGroups().orEmpty(),
                        membership = graph?.getGroupMembership().orEmpty(),
                    )
                // Экземпляр могли добавить повторно: подставляем уже выбранную группу.
                selected = GroupWidgetState.groupId(this@GroupWidgetConfigureActivity, glanceId(appWidgetId))
            }
            GroupWidgetConfigScreen(
                items = items,
                selected = selected,
                onSelect = { selected = it },
                onConfirm = { save(appWidgetId, it) },
                onCancel = { cancel() },
            )
        }
    }

    private fun glanceId(appWidgetId: Int) = GlanceAppWidgetManager(applicationContext).getGlanceIdBy(appWidgetId)

    private fun save(
        appWidgetId: Int,
        groupId: Long,
    ) {
        lifecycleScope.launch {
            val id = glanceId(appWidgetId)
            GroupWidgetState.setGroupId(applicationContext, id, groupId)
            GroupGlanceWidget().update(applicationContext, id)
            setResult(
                RESULT_OK,
                Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
            )
            finish()
        }
    }

    private fun cancel() {
        setResult(RESULT_CANCELED)
        finish()
    }
}

/** Список групп карточками, как на экране групп: выбор одной и подтверждение в шапке. */
@Composable
private fun GroupWidgetConfigScreen(
    items: List<GroupItem>,
    selected: Long?,
    onSelect: (Long) -> Unit,
    onConfirm: (Long) -> Unit,
    onCancel: () -> Unit,
) {
    val spacing = LocalSpacing.current
    WidgetConfigScaffold(
        title = stringResource(R.string.group_widget_config_title),
        confirmEnabled = selected != null,
        confirmTestTag = "group_config_confirm",
        onBack = onCancel,
        onConfirm = { selected?.let(onConfirm) },
    ) {
        if (items.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Filled.Label,
                title = stringResource(R.string.groups_empty),
                description = stringResource(R.string.groups_empty_desc),
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
                modifier = Modifier.weight(1f).selectableGroup(),
            ) {
                items(items, key = { it.group.id }) { item ->
                    WidgetOptionRow(
                        title = item.group.title,
                        subtitle =
                            pluralStringResource(
                                R.plurals.group_members_count,
                                item.contactCount,
                                item.contactCount,
                            ),
                        footnote = contactAccountLabel(item.group.account),
                        selected = selected == item.group.id,
                        testTag = "group_option_${item.group.id}",
                        onSelect = { onSelect(item.group.id) },
                    )
                }
            }
        }
    }
}
