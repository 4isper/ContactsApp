package com.m4isper.contactsapp.presentation.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Перерисовывает все виджеты разом. Нужен настройкам, которые влияют не только
 * на избранное: порядок имён, скрытие номеров и язык меняют вид всех виджетов,
 * а контентный триггер ловит только изменения контактов.
 */
fun refreshAllWidgets(context: Context) {
    val app = context.applicationContext
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
        ContactsGlanceWidget().updateAll(app)
        BirthdaysGlanceWidget().updateAll(app)
        GroupGlanceWidget().updateAll(app)
        ContactCardGlanceWidget().updateAll(app)
        QuickDialGlanceWidget().updateAll(app)
    }
}
