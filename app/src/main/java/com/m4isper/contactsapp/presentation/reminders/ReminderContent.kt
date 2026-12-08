package com.m4isper.contactsapp.presentation.reminders

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.app.NotificationCompat
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.EventKind
import com.m4isper.contactsapp.domain.reminders.OccasionKind
import com.m4isper.contactsapp.domain.reminders.UpcomingOccasion
import com.m4isper.contactsapp.presentation.settings.REMINDERS_CHANNEL_ID
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Уведомление о ближайших праздниках: тап открывает карточку, кнопки — звонок
 * и SMS ближайшему. [phone] пустой, если у контакта нет номера.
 */
internal fun buildReminderNotification(
    context: Context,
    upcoming: List<UpcomingOccasion>,
    phone: String?,
): Notification {
    val text = reminderText(context, upcoming)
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
            .setContentTitle(reminderTitle(context, upcoming.size))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
    addContactActions(context, builder, phone)
    return builder.build()
}

/** Заголовок с числом событий в правильной форме: «1 событие», «8 событий». */
private fun reminderTitle(
    context: Context,
    count: Int,
): String =
    context.resources.getQuantityString(
        R.plurals.reminders_notification_title,
        count,
        count,
    )

/** Строки уведомления: видимые события и «и ещё N» вместо молчаливой обрезки. */
private fun reminderText(
    context: Context,
    upcoming: List<UpcomingOccasion>,
): String {
    val digest = reminderDigest(upcoming)
    val lines = digest.shown.map { it.line(context) }.toMutableList()
    if (digest.hidden > 0) {
        lines +=
            context.resources.getQuantityString(
                R.plurals.reminders_more,
                digest.hidden,
                digest.hidden,
            )
    }
    return lines.joinToString("\n")
}

/** Кнопки звонка и SMS: только когда у ближайшего контакта есть номер. */
private fun addContactActions(
    context: Context,
    builder: NotificationCompat.Builder,
    phone: String?,
) {
    if (phone == null) return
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

/** Строка уведомления: имя, повод и когда он наступит. */
private fun UpcomingOccasion.line(context: Context): String =
    context.getString(
        R.string.reminders_line,
        contactName,
        context.label(kind, eventKind),
        context.whenText(daysLeft, date),
    )

/** Повод на языке приложения: у события важен его вид, а не родовое «событие». */
private fun Context.label(
    kind: OccasionKind,
    eventKind: EventKind?,
): String =
    getString(
        when {
            kind == OccasionKind.BIRTHDAY -> R.string.reminders_birthday
            eventKind == EventKind.ANNIVERSARY -> R.string.reminders_anniversary
            else -> R.string.reminders_event
        },
    )

/** «Сегодня», «завтра» или «через N дней» с короткой датой. */
private fun Context.whenText(
    daysLeft: Int,
    date: LocalDate,
): String =
    when (daysLeft) {
        0 -> getString(R.string.reminders_today)
        1 -> getString(R.string.reminders_tomorrow)
        else ->
            resources.getQuantityString(
                R.plurals.reminders_in_days,
                daysLeft,
                daysLeft,
                date.shortDate(this),
            )
    }

/** Дата в формате языка приложения: 10 дек. или Dec 10. */
private fun LocalDate.shortDate(context: Context): String =
    format(
        DateTimeFormatter
            .ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(context.resources.configuration.locales[0]),
    )
