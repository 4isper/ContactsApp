package com.m4isper.contactsapp.presentation.reminders

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.presentation.widget.WidgetContentTriggers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Восстанавливает будильник напоминаний после перезагрузки, смены времени или часового пояса. */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        if (intent?.action !in RESCHEDULE_ACTIONS) return
        // JobScheduler не переживает перезагрузку вместе с content-trigger'ами: ставим заново.
        WidgetContentTriggers.schedule(context.applicationContext)
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_CONTACTS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    return@launch
                }
                val graph = (appContext as? ContactsApp)?.appGraph ?: return@launch
                val settings = graph.observeSettings().first()
                if (settings.remindersEnabled) {
                    BirthdayReminderScheduler(appContext).schedule(settings.reminderTime)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        /** Будильник живёт в локальном времени: после смены пояса его нужно пересчитать. */
        val RESCHEDULE_ACTIONS =
            setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_TIME_CHANGED,
            )
    }
}
