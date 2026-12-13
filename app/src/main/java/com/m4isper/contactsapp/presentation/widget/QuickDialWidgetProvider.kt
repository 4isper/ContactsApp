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
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.MainActivity
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.ContactSummary
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.flow.first

/**
 * Быстрый набор 4×1: до четырёх контактов в ряд, тап по кружку открывает диалер.
 * Пустой слот — плюс, который ведёт в выбор контактов.
 */
class QuickDialGlanceWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) = render(context, loadSlots(context, id), appWidgetIdOrNull(context, id))

    /**
     * Превью в списке виджетов: без выбранных контактов показываем ближайших
     * избранных, иначе слоты выглядели бы пустыми плюсами.
     */
    override suspend fun providePreview(
        context: Context,
        widgetCategory: Int,
    ) = render(context, loadPreviewSlots(context), null)

    private suspend fun render(
        context: Context,
        slots: List<QuickDialSlot>,
        appWidgetId: Int?,
    ) {
        val addLabel = context.withAppLanguage().getString(R.string.quick_dial_add)
        val configure =
            appWidgetId?.let { widgetId ->
                Intent(context, QuickDialConfigureActivity::class.java)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        val openApp = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        provideContent {
            GlanceTheme {
                QuickDialRow(
                    slots = slots,
                    addLabel = addLabel,
                    addAction = actionStartActivity(configure ?: openApp),
                )
            }
        }
    }

    /** Превью: избранные, а если их нет — первые контакты из списка. */
    private suspend fun loadPreviewSlots(context: Context): List<QuickDialSlot> {
        // Без доступа к контактам превью пустое: провайдер ответил бы SecurityException,
        // а превью публикуется при каждом запуске приложения, ещё до экрана разрешений.
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        if (!granted || graph == null) return emptySlots()
        val favorites = graph.observeFavorites().first().take(SLOTS)
        val summaries =
            if (favorites.isEmpty()) {
                graph
                    .getContacts()
                    .take(SLOTS)
                    .map { details ->
                        ContactSummary(
                            contactId = details.contactId,
                            name = details.name,
                            phone = details.primaryPhone?.number,
                            email = details.primaryEmail?.address,
                        )
                    }
            } else {
                graph.getContactSummaries(favorites.toSet()).sortedBy { it.name }
            }
        val chosen =
            summaries.map { summary ->
                QuickDialSlot.Contact(summary, initialsOf(summary.name))
            }
        return chosen + List((SLOTS - chosen.size).coerceAtLeast(0)) { QuickDialSlot.Empty }
    }

    private fun emptySlots(): List<QuickDialSlot> = List(SLOTS) { QuickDialSlot.Empty }

    private suspend fun loadSlots(
        context: Context,
        id: GlanceId,
    ): List<QuickDialSlot> {
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        val ids =
            if (granted && graph != null) {
                QuickDialWidgetState.contactIds(context, id)
            } else {
                emptyList()
            }
        val byId = graph?.getContactSummaries(ids.toSet())?.associateBy { it.contactId }.orEmpty()
        // Порядок слотов — порядок выбора, а не порядок выдачи провайдера.
        val chosen =
            ids.map { contactId ->
                byId[contactId]?.let { contact ->
                    QuickDialSlot.Contact(contact, initialsOf(contact.name))
                } ?: QuickDialSlot.Empty
            }
        return chosen + List((SLOTS - chosen.size).coerceAtLeast(0)) { QuickDialSlot.Empty }
    }

    companion object {
        /** Сколько контактов влезает в виджет 4×1: тот же предел у экрана выбора. */
        const val SLOTS = 4
    }
}

/** Слот быстрого набора: контакт с инициалами или пустое место под плюс. */
private sealed interface QuickDialSlot {
    data class Contact(
        val contact: ContactSummary,
        val initials: String,
    ) : QuickDialSlot

    data object Empty : QuickDialSlot
}

/** Инициалы для кружка: первые буквы первых двух слов, «АК» — «Анна Каренина». */
internal fun initialsOf(name: String): String =
    name
        .split(' ')
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { word -> word.firstOrNull()?.uppercaseChar() }
        .joinToString("")

@Composable
private fun QuickDialRow(
    slots: List<QuickDialSlot>,
    addLabel: String,
    addAction: Action,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            GlanceModifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        slots.forEachIndexed { index, slot ->
            if (index > 0) Spacer(modifier = GlanceModifier.size(4.dp))
            Box(modifier = GlanceModifier.defaultWeight()) {
                when (slot) {
                    is QuickDialSlot.Contact -> QuickDialContact(slot)
                    QuickDialSlot.Empty -> QuickDialEmpty(addLabel, addAction)
                }
            }
        }
    }
}

/** Кружок с инициалами и подписью: тап открывает диалер с номером контакта. */
@Composable
private fun QuickDialContact(slot: QuickDialSlot.Contact) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Box(
            modifier =
                GlanceModifier
                    .size(44.dp)
                    .cornerRadius(22.dp)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .clickable(actionStartActivity(dialIntent(slot.contact.phone)))
                    .semantics { contentDescription = slot.contact.name }
                    .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = slot.initials,
                style =
                    TextStyle(
                        fontWeight = FontWeight.Medium,
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 16.sp,
                    ),
                maxLines = 1,
            )
        }
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = slot.contact.name,
            style =
                TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

/** Пустой слот: плюс открывает выбор контактов. */
@Composable
private fun QuickDialEmpty(
    addLabel: String,
    addAction: Action,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Box(
            modifier =
                GlanceModifier
                    .size(44.dp)
                    .cornerRadius(22.dp)
                    .background(GlanceTheme.colors.surface)
                    .clickable(addAction)
                    .semantics { contentDescription = addLabel }
                    .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "+",
                style =
                    TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 20.sp,
                    ),
                maxLines = 1,
            )
        }
    }
}

/** Диалер с номером; без номера открывается пустой диалер, а не падение. */
private fun dialIntent(phone: String?): Intent =
    if (phone == null) {
        Intent(Intent.ACTION_DIAL)
    } else {
        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}"))
    }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

/** Приёмник: чистим состояние, когда убрали последний экземпляр. */
class QuickDialWidgetProvider : WidgetReceiver() {
    override val glanceAppWidget = QuickDialGlanceWidget()

    override fun onDeleted(
        context: Context,
        appWidgetIds: IntArray,
    ) {
        super.onDeleted(context, appWidgetIds)
        clearStateOnDelete(context, QuickDialWidgetProvider::class.java, appWidgetIds, QuickDialWidgetState::clear)
    }
}
