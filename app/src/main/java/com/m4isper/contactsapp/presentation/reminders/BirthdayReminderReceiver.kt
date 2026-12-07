package com.m4isper.contactsapp.presentation.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.reminders.OccasionKind
import com.m4isper.contactsapp.domain.reminders.UpcomingOccasion
import com.m4isper.contactsapp.domain.reminders.upcomingOccasions
import com.m4isper.contactsapp.presentation.settings.REMINDERS_CHANNEL_ID
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Приёмник будильника: собирает праздники и показывает уведомление. */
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
        if (ContextCompat.checkSelfPermission(rawContext, Manifest.permission.READ_CONTACTS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val graph = (rawContext.applicationContext as? ContactsApp)?.appGraph ?: return
        val settings = graph.observeSettings().first()
        val contacts = if (settings.remindersEnabled) graph.getContacts() else emptyList()
        val upcoming =
            if (settings.remindersEnabled) {
                upcomingOccasions(
                    contacts = contacts,
                    leadDays = settings.reminderLeadDays,
                    today = LocalDate.now(),
                    nameOrder = settings.nameOrder,
                )
            } else {
                emptyList()
            }
        // Кнопки звонка и SMS — для ближайшего праздника: он же первый в списке.
        val nearestPhone =
            upcoming
                .firstOrNull()
                ?.let { first -> contacts.firstOrNull { it.contactId == first.contactId } }
                ?.primaryPhone
                ?.number
        // Строки уведомления — на языке приложения, а не на языке системы.
        val context = rawContext.withAppLanguage()
        // Уведомление показываем только с разрешения: на Android 13+ его нужно запросить.
        if (upcoming.isNotEmpty()) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                createChannel(context)
                val manager = NotificationManagerCompat.from(context)
                manager.notify(NOTIFICATION_ID, buildReminderNotification(context, upcoming, nearestPhone))
            }
        }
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

    private companion object {
        val CHANNEL_ID = REMINDERS_CHANNEL_ID
        const val NOTIFICATION_ID = 4201
    }
}

/**
 * Уведомление о ближайших праздниках: тап открывает карточку, кнопки — звонок
 * и SMS ближайшему. [phone] пустой, если у контакта нет номера.
 */
internal fun buildReminderNotification(
    context: Context,
    upcoming: List<UpcomingOccasion>,
    phone: String?,
): android.app.Notification {
    val title =
        context.getString(
            R.string.reminders_notification_title,
            upcoming.size,
        )
    val text = upcoming.joinToString("\n") { occasion -> occasion.line(context) }
    // Нажатие открывает карточку контакта из уведомления.
    val open =
        PendingIntent.getActivity(
            context,
            0,
            openContactIntent(context, upcoming.first().contactId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    val builder =
        NotificationCompat
            .Builder(context, REMINDERS_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
    if (phone != null) {
        builder.addAction(
            R.drawable.ic_shortcut_call,
            context.getString(R.string.reminders_action_call),
            actionIntent(context, Intent.ACTION_DIAL, "tel:${Uri.encode(phone)}", 1),
        )
        builder.addAction(
            R.drawable.ic_shortcut_message,
            context.getString(R.string.reminders_action_message),
            actionIntent(context, Intent.ACTION_SENDTO, "smsto:${Uri.encode(phone)}", 2),
        )
    }
    return builder.build()
}

/** Запрос на открытие карточки контакта. */
private fun openContactIntent(
    context: Context,
    contactId: Long,
): Intent =
    Intent(
        Intent.ACTION_VIEW,
        Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, contactId.toString()),
    ).apply {
        setPackage(context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

/** Действие уведомления: звонок или SMS идут во внешние приложения. */
private fun actionIntent(
    context: Context,
    action: String,
    data: String,
    requestCode: Int,
): PendingIntent =
    PendingIntent.getActivity(
        context,
        requestCode,
        Intent(action, Uri.parse(data)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

/** Строка уведомления для одного праздника. */
private fun UpcomingOccasion.line(context: Context): String {
    val kind =
        when (kind) {
            OccasionKind.BIRTHDAY -> context.getString(R.string.reminders_birthday)
            OccasionKind.EVENT -> context.getString(R.string.reminders_event)
        }
    return "$contactName — $kind, $date"
}
