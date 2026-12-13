package com.m4isper.contactsapp.presentation.reminders

import com.m4isper.contactsapp.domain.reminders.UpcomingOccasion

/** Сколько строк показываем в уведомлении: остальные уходят в «и ещё N». */
internal const val REMINDER_LINE_LIMIT = 5

/** Строки уведомления: ближайшие события и число тех, что не поместились. */
internal data class ReminderDigest(
    val shown: List<UpcomingOccasion>,
    val hidden: Int,
)

/**
 * Делит список на видимые строки и счётчик скрытых. Уведомление не должно терять
 * события молча: то, что не влезло в шторку, называется числом.
 */
internal fun reminderDigest(
    upcoming: List<UpcomingOccasion>,
    limit: Int = REMINDER_LINE_LIMIT,
): ReminderDigest = ReminderDigest(shown = upcoming.take(limit), hidden = (upcoming.size - limit).coerceAtLeast(0))
