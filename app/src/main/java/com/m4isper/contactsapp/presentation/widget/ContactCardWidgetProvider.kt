package com.m4isper.contactsapp.presentation.widget

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.AppWidgetId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.MainActivity
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.flow.first

/**
 * Карточка одного контакта: имя, номер и две кнопки — звонок и SMS.
 * Контакт выбирается при добавлении экземпляра и хранится в [ContactWidgetState].
 */
class ContactCardGlanceWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) = render(context, loadContact(context, id), (id as? AppWidgetId)?.appWidgetId)

    /**
     * Превью: карточка первого избранного, иначе первого контакта. Пустое
     * «контакт не выбран» в списке виджетов ничего не рассказывает.
     */
    override suspend fun providePreview(
        context: Context,
        widgetCategory: Int,
    ) = render(context, loadPreview(context), null)

    private suspend fun render(
        context: Context,
        state: ContactCardState,
        appWidgetId: Int?,
    ) {
        val localized = context.withAppLanguage()
        val noContact = localized.getString(R.string.contact_widget_no_contact)
        val noContactHint = localized.getString(R.string.contact_widget_no_contact_hint)
        val noPermission = localized.getString(R.string.widget_no_permission)
        val noPermissionHint = localized.getString(R.string.widget_no_permission_hint)
        val callLabel = localized.getString(R.string.contact_widget_action_call)
        val messageLabel = localized.getString(R.string.contact_widget_action_message)
        val openApp = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val chooseContact =
            appWidgetId?.let { widgetId ->
                Intent(context, ContactWidgetConfigureActivity::class.java)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        provideContent {
            GlanceTheme {
                ContactCard(
                    state = state,
                    noContact = noContact,
                    noContactHint = noContactHint,
                    noPermission = noPermission,
                    noPermissionHint = noPermissionHint,
                    callLabel = callLabel,
                    messageLabel = messageLabel,
                    openApp = openApp,
                    chooseContact = chooseContact,
                )
            }
        }
    }

    private suspend fun loadPreview(context: Context): ContactCardState {
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        if (!granted || graph == null) {
            return if (granted) ContactCardState.NoContact else ContactCardState.NoPermission
        }
        val favoriteId = graph.observeFavorites().first().firstOrNull()
        val contact =
            if (favoriteId != null) {
                graph.getContactSummaries(setOf(favoriteId)).firstOrNull()
            } else {
                graph.getContactSummaries(graph.getContacts().map { it.contactId }.toSet()).firstOrNull()
            }
        return if (contact == null) {
            ContactCardState.NoContact
        } else {
            ContactCardState.Content(
                contactId = contact.contactId,
                name = contact.name,
                phone = contact.phone ?: contact.email,
                hideNumber = true,
            )
        }
    }

    private suspend fun loadContact(
        context: Context,
        id: GlanceId,
    ): ContactCardState {
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        if (!granted || graph == null) {
            return if (granted) ContactCardState.NoContact else ContactCardState.NoPermission
        }
        val contactId = ContactWidgetState.contactId(context, id)
        val contact =
            contactId?.let { idToFind ->
                graph
                    .getContactSummaries(setOf(idToFind))
                    .firstOrNull()
            }
        return if (contact == null) {
            ContactCardState.NoContact
        } else {
            // Номер нужен кнопкам, но показывать его можно запретить настройкой.
            ContactCardState.Content(
                contactId = contact.contactId,
                name = contact.name,
                phone = contact.phone ?: contact.email,
                hideNumber = graph.observeSettings().first().widgetHideNumbers,
            )
        }
    }
}

/** Данные карточки: выбранный контакт, «не выбран» или нет доступа. */
private sealed interface ContactCardState {
    data class Content(
        val contactId: Long,
        val name: String,
        val phone: String?,
        val hideNumber: Boolean,
    ) : ContactCardState

    data object NoContact : ContactCardState

    data object NoPermission : ContactCardState
}

@Composable
private fun ContactCard(
    state: ContactCardState,
    noContact: String,
    noContactHint: String,
    noPermission: String,
    noPermissionHint: String,
    callLabel: String,
    messageLabel: String,
    openApp: Intent,
    chooseContact: Intent?,
) {
    Scaffold(backgroundColor = GlanceTheme.colors.widgetBackground) {
        when (state) {
            ContactCardState.NoPermission ->
                WidgetMessage(noPermission, actionStartActivity(openApp), noPermissionHint)

            ContactCardState.NoContact ->
                WidgetMessage(
                    text = noContact,
                    action = actionStartActivity(chooseContact ?: openApp),
                    hint = noContactHint,
                )

            is ContactCardState.Content -> ContactCardContent(state, callLabel, messageLabel)
        }
    }
}

@Composable
private fun ContactCardContent(
    state: ContactCardState.Content,
    callLabel: String,
    messageLabel: String,
) {
    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .cornerRadius(16.dp)
                .background(GlanceTheme.colors.secondaryContainer)
                .padding(16.dp),
    ) {
        Text(
            text = state.name,
            style =
                TextStyle(
                    fontWeight = FontWeight.Medium,
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 18.sp,
                ),
            maxLines = 2,
        )
        if (state.phone != null && !state.hideNumber) {
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = state.phone.ltrIsolated(),
                style =
                    TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp,
                    ),
                maxLines = 1,
            )
        }
        Spacer(modifier = GlanceModifier.defaultWeight())
        if (state.phone != null) {
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                ContactAction(
                    label = callLabel,
                    intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(state.phone)}")),
                    modifier = GlanceModifier.defaultWeight(),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                ContactAction(
                    label = messageLabel,
                    intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(state.phone)}")),
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
        }
    }
}

/** Кнопка действия: фон primary, белая подпись, тап уводит во внешнее приложение. */
@Composable
private fun ContactAction(
    label: String,
    intent: Intent,
    modifier: GlanceModifier = GlanceModifier,
) {
    Box(
        modifier =
            modifier
                .cornerRadius(20.dp)
                .background(GlanceTheme.colors.primary)
                .clickable(actionStartActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)))
                .semantics { contentDescription = label }
                .height(36.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style =
                TextStyle(
                    color = GlanceTheme.colors.onPrimary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

/** Приёмник: при удалении последнего экземпляра чистим сохранённые ключи. */
class ContactCardWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = ContactCardGlanceWidget()

    override fun onDeleted(
        context: Context,
        appWidgetIds: IntArray,
    ) {
        super.onDeleted(context, appWidgetIds)
        clearStateOnDelete(context, ContactCardWidgetProvider::class.java, appWidgetIds, ContactWidgetState::clear)
    }
}
