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
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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

/** Выбор контакта для карточки: поиск, список, подтверждение. */
class ContactWidgetConfigureActivity : ComponentActivity() {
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
            var contacts by remember { mutableStateOf<List<WidgetContact>>(emptyList()) }
            var query by remember { mutableStateOf("") }
            var selected by remember { mutableStateOf<Long?>(null) }
            LaunchedEffect(Unit) {
                contacts =
                    graph
                        ?.getContacts()
                        .orEmpty()
                        .map { details ->
                            WidgetContact(details.contactId, details.name, details.primaryPhone?.number)
                        }
                // Экземпляр могли добавить повторно: подставляем уже выбранный контакт.
                selected = ContactWidgetState.contactId(this@ContactWidgetConfigureActivity, glanceId(appWidgetId))
            }
            ContactWidgetConfigScreen(
                contacts = contacts,
                query = query,
                onQueryChange = { query = it },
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
        contactId: Long,
    ) {
        lifecycleScope.launch {
            val id = glanceId(appWidgetId)
            ContactWidgetState.setContactId(applicationContext, id, contactId)
            updateWidgets(applicationContext, ContactCardWidgetProvider::class.java, ContactCardGlanceWidget())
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

/** Фильтр списка по введённому тексту: общий для пикеров карточки и быстрого набора. */
internal fun filterWidgetContacts(
    contacts: List<WidgetContact>,
    query: String,
): List<WidgetContact> =
    if (query.isBlank()) {
        contacts
    } else {
        contacts.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }

/** Строка выбора: имя и номер, по которому его легко отличить от тёзки. */
internal data class WidgetContact(
    val contactId: Long,
    val name: String,
    val phone: String?,
)

/** Список контактов карточками с аватаром: выбранный подсвечивается, как в списке контактов. */
@Composable
private fun ContactWidgetConfigScreen(
    contacts: List<WidgetContact>,
    query: String,
    onQueryChange: (String) -> Unit,
    selected: Long?,
    onSelect: (Long) -> Unit,
    onConfirm: (Long) -> Unit,
    onCancel: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val visible = remember(contacts, query) { filterWidgetContacts(contacts, query) }
    WidgetConfigScaffold(
        title = stringResource(R.string.contact_widget_config_title),
        confirmEnabled = selected != null,
        confirmTestTag = "contact_config_confirm",
        onBack = onCancel,
        onConfirm = { selected?.let(onConfirm) },
    ) {
        if (contacts.isNotEmpty()) {
            SearchField(
                value = query,
                onValueChange = onQueryChange,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = spacing.s)
                        .testTag("contact_config_search"),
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
                    modifier = Modifier.weight(1f).selectableGroup(),
                ) {
                    items(visible, key = { it.contactId }) { contact ->
                        WidgetOptionRow(
                            title = contact.name,
                            subtitle = contact.phone?.ltrIsolated(),
                            avatarName = contact.name,
                            selected = selected == contact.contactId,
                            testTag = "contact_option_${contact.contactId}",
                            onSelect = { onSelect(contact.contactId) },
                        )
                    }
                }
        }
    }
}
