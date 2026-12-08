package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Все виджеты приложения: один список и для перерисовки, и для учёта экземпляров. */
internal val WIDGET_PROVIDERS: List<Class<out AppWidgetProvider>> =
    listOf(
        ContactsWidgetProvider::class.java,
        BirthdaysWidgetProvider::class.java,
        GroupWidgetProvider::class.java,
        ContactCardWidgetProvider::class.java,
        QuickDialWidgetProvider::class.java,
    )

/**
 * Перерисовывает все виджеты разом. Нужен настройкам, которые влияют не только
 * на избранное: порядок имён, скрытие номеров и язык меняют вид всех виджетов,
 * а контентный триггер ловит только изменения контактов.
 */
fun refreshAllWidgets(context: Context) {
    val app = context.applicationContext
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch { updateAllWidgets(app) }
}

/**
 * То же в корутине вызывающего: служба обновления держит задачу до конца работы,
 * поэтому перерисовка обязана закончиться до [android.app.job.JobService.jobFinished].
 */
internal suspend fun updateAllWidgets(context: Context) {
    updateWidgets(context, ContactsWidgetProvider::class.java, ContactsGlanceWidget())
    updateWidgets(context, BirthdaysWidgetProvider::class.java, BirthdaysGlanceWidget())
    updateWidgets(context, GroupWidgetProvider::class.java, GroupGlanceWidget())
    updateWidgets(context, ContactCardWidgetProvider::class.java, ContactCardGlanceWidget())
    updateWidgets(context, QuickDialWidgetProvider::class.java, QuickDialGlanceWidget())
}

/**
 * Перерисовывает экземпляры одного виджета.
 *
 * Не через `updateAll()`: он ищет экземпляры по имени класса виджета в своём
 * хранилище, а после минфикации имя меняется от сборки к сборке, и в хранилище
 * остаются чужие записи — тогда один виджет рисуется на месте другого. ComponentName
 * приёмника берётся из манифеста и не меняется, поэтому id всегда свои.
 */
internal suspend fun updateWidgets(
    context: Context,
    provider: Class<out AppWidgetProvider>,
    widget: GlanceAppWidget,
) {
    val app = context.applicationContext
    val manager = GlanceAppWidgetManager(app)
    AppWidgetManager
        .getInstance(app)
        .getAppWidgetIds(ComponentName(app, provider))
        .forEach { appWidgetId -> widget.update(app, manager.getGlanceIdBy(appWidgetId)) }
}

/** Есть ли на экране хотя бы один экземпляр нашего виджета. */
internal fun anyWidgetsPinned(context: Context): Boolean {
    val manager = AppWidgetManager.getInstance(context)
    return WIDGET_PROVIDERS.any { provider ->
        manager.getAppWidgetIds(ComponentName(context, provider)).isNotEmpty()
    }
}
