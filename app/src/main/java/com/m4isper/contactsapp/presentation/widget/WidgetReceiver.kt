package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/**
 * Общий предок приёмников: имена и номера контактов видны не только в избранном,
 * поэтому задачу на изменения контактов ставит любой виджет, а не только первый
 * добавленный. Убирают последний экземпляр — задачу снимаем.
 */
abstract class WidgetReceiver : GlanceAppWidgetReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        super.onReceive(context, intent)
        when (intent.action) {
            AppWidgetManager.ACTION_APPWIDGET_UPDATE,
            AppWidgetManager.ACTION_APPWIDGET_ENABLED,
            -> WidgetContentTriggers.schedule(context)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Последний экземпляр убрали — следить за контактами больше незачем.
        if (!anyWidgetsPinned(context)) WidgetContentTriggers.cancel(context)
    }
}
