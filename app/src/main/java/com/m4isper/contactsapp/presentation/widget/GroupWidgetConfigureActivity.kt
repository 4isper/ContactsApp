package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.lifecycleScope
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.ui.theme.ContactsAppTheme
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/**
 * Экран выбора группы для виджета: система запускает его при добавлении
 * экземпляра и ждёт RESULT_OK с его id.
 */
class GroupWidgetConfigureActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId =
            intent
                ?.extras
                ?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            cancel()
            return
        }
        val graph = (application as? ContactsApp)?.appGraph
        setContent {
            var groups by remember { mutableStateOf<List<ContactGroup>>(emptyList()) }
            var selected by remember { mutableStateOf<Long?>(null) }
            LaunchedEffect(Unit) {
                groups = graph?.getGroups().orEmpty()
                // Экземпляр могли добавить повторно: подставляем уже выбранную группу.
                selected = GroupWidgetState.groupId(this@GroupWidgetConfigureActivity, glanceId(appWidgetId))
            }
            ContactsAppTheme(dynamicColor = false) {
                GroupWidgetConfigScreen(
                    groups = groups,
                    selected = selected,
                    onSelect = { selected = it },
                    onConfirm = { save(appWidgetId, it) },
                    onCancel = { cancel() },
                )
            }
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

/** Список групп с выбором одной: применяем и закрываем. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupWidgetConfigScreen(
    groups: List<ContactGroup>,
    selected: Long?,
    onSelect: (Long) -> Unit,
    onConfirm: (Long) -> Unit,
    onCancel: () -> Unit,
) {
    val spacing = LocalSpacing.current
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.group_widget_config_title)) })
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
        ) {
            if (groups.isEmpty()) {
                Text(
                    text = stringResource(R.string.groups_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(spacing.m),
                )
            }
            LazyColumn(modifier = Modifier.weight(1f).selectableGroup()) {
                items(groups, key = { it.id }) { group ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .testTag("group_option_${group.id}")
                                .selectable(
                                    selected = selected == group.id,
                                    role = Role.RadioButton,
                                    onClick = { onSelect(group.id) },
                                ).heightIn(min = spacing.xxl + spacing.xl)
                                .padding(horizontal = spacing.m),
                    ) {
                        RadioButton(selected = selected == group.id, onClick = null)
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = spacing.m),
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(spacing.m),
            ) {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.widget_config_cancel))
                }
                Spacer(modifier = Modifier.width(spacing.s))
                Button(
                    onClick = { selected?.let(onConfirm) },
                    enabled = selected != null,
                    modifier = Modifier.testTag("group_config_confirm"),
                ) {
                    Text(stringResource(R.string.widget_config_confirm))
                }
            }
        }
    }
}
