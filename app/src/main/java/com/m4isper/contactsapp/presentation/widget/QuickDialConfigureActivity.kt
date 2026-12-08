package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.lifecycleScope
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import com.m4isper.contactsapp.ui.components.EmptyState
import com.m4isper.contactsapp.ui.components.SearchField
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/** Выбор до четырёх контактов для быстрого набора: поиск, отметки, подтверждение. */
class QuickDialConfigureActivity : ComponentActivity() {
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
            updateWidgets(applicationContext, QuickDialWidgetProvider::class.java, QuickDialGlanceWidget())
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

/** Загрузка списка и выбор до [QuickDialGlanceWidget.SLOTS] контактов. */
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
    QuickDialConfigScreen(
        contacts = contacts,
        query = query,
        onQueryChange = { query = it },
        selected = selected,
        onToggle = { id ->
            selected =
                when {
                    id in selected -> selected - id
                    selected.size < QuickDialGlanceWidget.SLOTS -> selected + id
                    else -> selected
                }
        },
        onConfirm = onConfirm,
        onCancel = onCancel,
    )
}

/** Список контактов с отметками: сколько уже выбрано, видно в шапке. */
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
    val visible = remember(contacts, query) { filterWidgetContacts(contacts, query) }
    val limitReached = selected.size >= QuickDialGlanceWidget.SLOTS
    WidgetConfigScaffold(
        title = stringResource(R.string.quick_dial_config_title, QuickDialGlanceWidget.SLOTS),
        subtitle =
            stringResource(
                R.string.quick_dial_config_count,
                selected.size,
                QuickDialGlanceWidget.SLOTS,
            ),
        confirmEnabled = selected.isNotEmpty(),
        confirmTestTag = "quick_dial_confirm",
        onBack = onCancel,
        onConfirm = { onConfirm(selected) },
    ) {
        if (contacts.isNotEmpty()) {
            SearchField(
                value = query,
                onValueChange = onQueryChange,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = spacing.s)
                        .testTag("quick_dial_search"),
            )
        }
        when {
            contacts.isEmpty() ->
                EmptyState(
                    icon = Icons.Filled.Person,
                    title = stringResource(R.string.picker_no_contacts),
                    modifier = Modifier.weight(1f),
                )

            visible.isEmpty() ->
                EmptyState(
                    icon = Icons.Filled.Search,
                    title = stringResource(R.string.contacts_search_empty, query),
                    primaryLabel = stringResource(R.string.action_clear_search),
                    onPrimaryClick = { onQueryChange("") },
                    modifier = Modifier.weight(1f),
                )

            else ->
                LazyColumn(
                    contentPadding = PaddingValues(vertical = spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    modifier = Modifier.weight(1f),
                ) {
                    items(visible, key = { it.contactId }) { contact ->
                        val checked = contact.contactId in selected
                        WidgetOptionRow(
                            title = contact.name,
                            subtitle = contact.phone?.ltrIsolated(),
                            avatarName = contact.name,
                            selected = checked,
                            multiple = true,
                            enabled = checked || !limitReached,
                            testTag = "quick_dial_option_${contact.contactId}",
                            onSelect = { onToggle(contact.contactId) },
                        )
                    }
                }
        }
    }
}
