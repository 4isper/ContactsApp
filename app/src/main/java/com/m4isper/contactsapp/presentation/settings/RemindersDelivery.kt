package com.m4isper.contactsapp.presentation.settings

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationManagerCompat

/** Идентификатор канала напоминаний: общий для приёмника и настроек. */
internal const val REMINDERS_CHANNEL_ID = "reminders"

/** Почему включить напоминания не удалось: нет разрешения или система не доставит уведомления. */
internal enum class EnableFailure {
    PermissionMissing,
    DeliveryBlocked,
}

/**
 * Причина, по которой переключатель остаётся выключенным. Разные причины требуют
 * разных слов: «нужно разрешение» и «уведомления выключены» лечатся по-разному.
 */
internal fun enableFailure(
    permissionGranted: Boolean,
    appNotificationsEnabled: Boolean,
    channelBlocked: Boolean,
): EnableFailure? =
    when {
        !permissionGranted -> EnableFailure.PermissionMissing
        !appNotificationsEnabled || channelBlocked -> EnableFailure.DeliveryBlocked
        else -> null
    }

/** Итоговое состояние переключателя: настройка включена и уведомления реально доставляются. */
internal fun remindersEffectivelyOn(
    enabled: Boolean,
    appNotificationsEnabled: Boolean,
    channelBlocked: Boolean,
): Boolean = enabled && appNotificationsEnabled && !channelBlocked

/** Уведомления приложения включены в системе. */
internal fun appNotificationsEnabled(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()

/** Канал напоминаний существует и заглушён пользователем. */
internal fun remindersChannelBlocked(context: Context): Boolean {
    val channel =
        NotificationManagerCompat.from(context).getNotificationChannel(REMINDERS_CHANNEL_ID)
            ?: return false
    return channel.importance == NotificationManager.IMPORTANCE_NONE
}
