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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.ui.theme.ContactsAppTheme
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/** Сколько контактов влезает в виджет 4×1. */
private const val SLOTS = 4

/** Выбор до четырёх контактов для быстрого набора: поиск, отметки, подтверждение. */
class QuickDialConfigureActivity : ComponentActivity() {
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
        setContent {
            QuickDialConfigRoute(
                appWidgetId = appWidgetId,
                glanceId = { glanceId(appWidgetId) },
                onConfirm = { ids -> save(appWidgetId, ids) },
                onCancel = { cancel() },
            )
        }
    }

    private fun glanceId(appWidgetId: Int) = GlanceAppWidgetManager(applicationContext).getGlanceIdBy(appWidgetId)

    private fun save(
        appWidgetId: Int,
        contactIds: List<Long>,
    ) {
        lifecycleScope.launch {
            val id = glanceId(appWidgetId)
            QuickDialWidgetState.setContactIds(applicationContext, id, contactIds)
            QuickDialGlanceWidget().updateAll(applicationContext)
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

/** Загрузка списка и выбор до четырёх: состояние живёт здесь, экран не знает о графе. */
@Composable
private fun QuickDialConfigRoute(
    appWidgetId: Int,
    glanceId: () -> GlanceId,
    onConfirm: (List<Long>) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val graph = (context.applicationContext as? ContactsApp)?.appGraph
    var contacts by remember { mutableStateOf<List<WidgetContact>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<List<Long>>(emptyList()) }
    LaunchedEffect(appWidgetId) {
        contacts =
            graph
                ?.getContacts()
                .orEmpty()
                .map { details ->
                    WidgetContact(details.contactId, details.name, details.primaryPhone?.number)
                }
        // Экземпляр могли добавить повторно: показываем уже выбранных.
        selected = QuickDialWidgetState.contactIds(context, glanceId())
    }
    ContactsAppTheme(dynamicColor = false) {
        QuickDialConfigScreen(
            contacts = contacts,
            query = query,
            onQueryChange = { query = it },
            selected = selected,
            onToggle = { id ->
                selected =
                    when {
                        id in selected -> selected - id
                        selected.size < SLOTS -> selected + id
                        else -> selected
                    }
            },
            onConfirm = onConfirm,
            onCancel = onCancel,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickDialConfigScreen(
    contacts: List<WidgetContact>,
    query: String,
    onQueryChange: (String) -> Unit,
    selected: List<Long>,
    onToggle: (Long) -> Unit,
    onConfirm: (List<Long>) -> Unit,
    onCancel: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val visible =
        remember(contacts, query) {
            if (query.isBlank()) {
                contacts
            } else {
                contacts.filter { it.name.contains(query, ignoreCase = true) }
            }
        }
    val limitReached = selected.size >= 4
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.quick_dial_config_title)) })
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.contact_widget_search)) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.m, vertical = spacing.s)
                        .testTag("quick_dial_search"),
            )
            Text(
                text =
                    if (limitReached) {
                        stringResource(R.string.quick_dial_config_full)
                    } else {
                        "${selected.size}/4"
                    },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.m),
            )
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(visible, key = { it.contactId }) { contact ->
                    val checked = contact.contactId in selected
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .testTag("quick_dial_option_${contact.contactId}")
                                .toggleable(
                                    value = checked,
                                    enabled = checked || !limitReached,
                                    role = Role.Checkbox,
                                    onValueChange = { onToggle(contact.contactId) },
                                ).heightIn(min = spacing.xxl + spacing.xl)
                                .padding(horizontal = spacing.m),
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null, enabled = checked || !limitReached)
                        Column(modifier = Modifier.padding(start = spacing.m)) {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                            )
                            contact.phone?.let { phone ->
                                Text(
                                    text = phone.ltrIsolated(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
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
                    onClick = { onConfirm(selected) },
                    enabled = selected.isNotEmpty(),
                    modifier = Modifier.testTag("quick_dial_confirm"),
                ) {
                    Text(stringResource(R.string.widget_config_confirm))
                }
            }
        }
    }
}
