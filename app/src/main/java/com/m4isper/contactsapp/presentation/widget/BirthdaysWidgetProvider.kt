package com.m4isper.contactsapp.presentation.widget

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.MainActivity
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.reminders.upcomingOccasions
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Виджет ближайших дней рождения и событий: данные те же, что у напоминаний,
 * поэтому отдельного хранилища не нужно. Показываем ближайшие [MAX_ROWS],
 * остальное — по скроллу списка.
 */
class BirthdaysGlanceWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val state = loadUpcoming(context)
        // Строки резолвим до композиции: Glance не перестраивает composition при смене локали.
        val localized = context.withAppLanguage()
        val title = localized.getString(R.string.birthdays_widget_title)
        val emptyText = localized.getString(R.string.birthdays_widget_empty)
        val emptyHint = localized.getString(R.string.birthdays_widget_empty_hint)
        val noPermission = localized.getString(R.string.widget_no_permission)
        val noPermissionHint = localized.getString(R.string.widget_no_permission_hint)
        val openApp =
            Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        provideContent {
            GlanceTheme {
                // Канон: на низком виджете шапка отдаёт место списку.
                val showTitleBar = LocalSize.current.height >= TITLE_BAR_MIN_HEIGHT
                BirthdaysContent(
                    state = state,
                    title = title,
                    emptyText = emptyText,
                    emptyHint = emptyHint,
                    noPermission = noPermission,
                    noPermissionHint = noPermissionHint,
                    packageName = context.packageName,
                    openApp = openApp,
                    showTitleBar = showTitleBar,
                )
            }
        }
    }

    private suspend fun loadUpcoming(context: Context): BirthdaysState {
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        if (!granted || graph == null) {
            // Без разрешения список пуст, но это не «нет праздников»: состояния разные.
            return if (granted) BirthdaysState.Empty else BirthdaysState.NoPermission
        }
        val settings = graph.observeSettings().first()
        val localized = context.withAppLanguage()
        val items =
            upcomingOccasions(
                contacts = graph.getContacts(),
                leadDays = settings.reminderLeadDays,
                today = LocalDate.now(),
                nameOrder = settings.nameOrder,
            ).take(MAX_ROWS)
                .map { occasion ->
                    BirthdayItem(
                        contactId = occasion.contactId,
                        name = occasion.contactName,
                        whenText = whenText(localized, occasion.daysLeft),
                    )
                }
        return if (items.isEmpty()) BirthdaysState.Empty else BirthdaysState.Content(items)
    }

    private fun whenText(
        context: Context,
        daysLeft: Int,
    ): String =
        when (daysLeft) {
            0 -> context.getString(R.string.birthdays_widget_today)
            1 -> context.getString(R.string.birthdays_widget_tomorrow)
            else ->
                context.resources.getQuantityString(
                    R.plurals.birthdays_widget_in_days,
                    daysLeft,
                    daysLeft,
                )
        }

    private companion object {
        const val MAX_ROWS = 8
    }
}

/** Данные виджета: список, пусто или нет доступа к контактам. */
private sealed interface BirthdaysState {
    data class Content(
        val items: List<BirthdayItem>,
    ) : BirthdaysState

    data object Empty : BirthdaysState

    data object NoPermission : BirthdaysState
}

/** Одна строка: имя и человеческая подпись («сегодня», «через 3 дня»). */
private data class BirthdayItem(
    val contactId: Long,
    val name: String,
    val whenText: String,
)

@Composable
private fun BirthdaysContent(
    state: BirthdaysState,
    title: String,
    emptyText: String,
    emptyHint: String,
    noPermission: String,
    noPermissionHint: String,
    packageName: String,
    openApp: Intent,
    showTitleBar: Boolean,
) {
    Scaffold(
        backgroundColor = GlanceTheme.colors.widgetBackground,
        titleBar =
            if (showTitleBar) {
                {
                    TitleBar(
                        startIcon = ImageProvider(R.drawable.ic_cake),
                        title = title,
                    )
                }
            } else {
                null
            },
    ) {
        when (state) {
            BirthdaysState.NoPermission ->
                WidgetMessage(
                    text = noPermission,
                    action = actionStartActivity(openApp),
                    hint = noPermissionHint,
                )

            BirthdaysState.Empty ->
                WidgetMessage(
                    text = emptyText,
                    action = actionStartActivity(openApp),
                    hint = emptyHint,
                )

            is BirthdaysState.Content -> BirthdaysList(state.items, packageName)
        }
    }
}

@Composable
private fun BirthdaysList(
    items: List<BirthdayItem>,
    packageName: String,
) {
    Box(modifier = GlanceModifier.fillMaxSize().cornerRadius(16.dp)) {
        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
            items(items) { item -> BirthdayRow(item, packageName) }
        }
    }
}

/**
 * Строка праздника: карточка как у избранного, но без телефона — только дата.
 * Геометрия та же: 12 dp снаружи, 16 dp радиус, зазор 4 dp, внутренние 12 dp.
 */
@Composable
private fun BirthdayRow(
    item: BirthdayItem,
    packageName: String,
) {
    Box(
        modifier =
            GlanceModifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
    ) {
        Box(
            modifier =
                GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(16.dp)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .clickable(actionStartActivity(contactIntent(packageName, item.contactId)))
                    .semantics { contentDescription = "${item.name}, ${item.whenText}" }
                    .padding(12.dp),
        ) {
            Column {
                Text(
                    text = item.name,
                    style =
                        TextStyle(
                            fontWeight = FontWeight.Medium,
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 14.sp,
                        ),
                    maxLines = 1,
                    modifier = GlanceModifier.semantics { contentDescription = "" },
                )
                Text(
                    text = item.whenText,
                    style =
                        TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        ),
                    maxLines = 1,
                    modifier = GlanceModifier.semantics { contentDescription = "" },
                )
            }
        }
    }
}

/** Приёмник виджета: обновление по системному тику, данных и смене контактов. */
class BirthdaysWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = BirthdaysGlanceWidget()
}
