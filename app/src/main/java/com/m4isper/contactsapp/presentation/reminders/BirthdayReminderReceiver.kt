package com.m4isper.contactsapp.presentation.reminders

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.di.AppGraph
import com.m4isper.contactsapp.domain.model.settings.AppSettings
import com.m4isper.contactsapp.domain.reminders.upcomingOccasions
import com.m4isper.contactsapp.presentation.settings.REMINDERS_CHANNEL_ID
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Приёмник будильника: собирает праздники, показывает уведомление и ставит следующий будильник. */
class BirthdayReminderReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                showReminder(appContext)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun showReminder(rawContext: Context) {
        val graph = (rawContext.applicationContext as? ContactsApp)?.appGraph ?: return
        val settings = graph.observeSettings().first()
        if (!settings.remindersEnabled) return
        // Будильник разовый: перевзводим его до любых ранних выходов, иначе цепочка
        // прервётся навсегда — например, если пользователь отозвал доступ к контактам.
        graph.reminderScheduler.schedule(settings.reminderTime)
        // Строки уведомления — на языке приложения, а не на языке системы.
        val context = rawContext.withAppLanguage()
        reminderNotification(context, graph, settings)?.let { notification ->
            // Проверка — в этом же блоке перед notify(): lint не прослеживает разрешение
            // через helper-функцию и иначе сообщает MissingPermission.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                createChannel(context)
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            }
        }
    }

    /** Уведомление или null: нет доступа к контактам или нечего показать. */
    private suspend fun reminderNotification(
        context: Context,
        graph: AppGraph,
        settings: AppSettings,
    ): Notification? {
        val contacts = if (hasReadContacts(context)) graph.getContacts() else emptyList()
        val upcoming =
            upcomingOccasions(
                contacts = contacts,
                leadDays = settings.reminderLeadDays,
                today = LocalDate.now(),
                nameOrder = settings.nameOrder,
            )
        if (upcoming.isEmpty()) return null
        // Кнопки звонка и SMS — для ближайшего праздника: он же первый в списке.
        val phone =
            contacts
                .firstOrNull { it.contactId == upcoming.first().contactId }
                ?.primaryPhone
                ?.number
        return buildReminderNotification(context, upcoming, phone)
    }

    private fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminders_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        manager.createNotificationChannel(channel)
    }

    private fun hasReadContacts(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    private companion object {
        val CHANNEL_ID = REMINDERS_CHANNEL_ID
        const val NOTIFICATION_ID = 4201
    }
}
