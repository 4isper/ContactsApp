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
import androidx.compose.material3.OutlinedTextField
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
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.ui.theme.ContactsAppTheme
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/** Выбор контакта для карточки: поиск, список, подтверждение. */
class ContactWidgetConfigureActivity : ComponentActivity() {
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
            ContactsAppTheme(dynamicColor = false) {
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
    }

    private fun glanceId(appWidgetId: Int) = GlanceAppWidgetManager(applicationContext).getGlanceIdBy(appWidgetId)

    private fun save(
        appWidgetId: Int,
        contactId: Long,
    ) {
        lifecycleScope.launch {
            val id = glanceId(appWidgetId)
            ContactWidgetState.setContactId(applicationContext, id, contactId)
            ContactCardGlanceWidget().updateAll(applicationContext)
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

@OptIn(ExperimentalMaterial3Api::class)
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
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.contact_widget_config_title)) })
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
                        .testTag("contact_config_search"),
            )
            LazyColumn(modifier = Modifier.weight(1f).selectableGroup()) {
                items(visible, key = { it.contactId }) { contact ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .testTag("contact_option_${contact.contactId}")
                                .selectable(
                                    selected = selected == contact.contactId,
                                    role = Role.RadioButton,
                                    onClick = { onSelect(contact.contactId) },
                                ).heightIn(min = spacing.xxl + spacing.xl)
                                .padding(horizontal = spacing.m),
                    ) {
                        RadioButton(selected = selected == contact.contactId, onClick = null)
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
                    onClick = { selected?.let(onConfirm) },
                    enabled = selected != null,
                    modifier = Modifier.testTag("contact_config_confirm"),
                ) {
                    Text(stringResource(R.string.widget_config_confirm))
                }
            }
        }
    }
}
