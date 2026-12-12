package com.m4isper.contactsapp.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.settings.SwipeAction

/** Действия свайпа по карточке контакта: от начала и от конца строки. */
data class SwipeActions(
    val start: SwipeAction = SwipeAction.DEFAULT_START,
    val end: SwipeAction = SwipeAction.DEFAULT_END,
)

/**
 * Свайп-действия из настроек. Задаются один раз в корне приложения: списки читают
 * их отсюда, чтобы не протаскивать два параметра через каждый уровень.
 */
val LocalSwipeActions = staticCompositionLocalOf { SwipeActions() }

/** Подпись действия: та же, что в меню быстрых действий и в листе настроек. */
@StringRes
internal fun SwipeAction.labelRes(): Int =
    when (this) {
        SwipeAction.CALL -> R.string.action_call
        SwipeAction.SMS -> R.string.action_send_sms
        SwipeAction.EMAIL -> R.string.action_send_email
        SwipeAction.NONE -> R.string.settings_swipe_none
    }

/**
 * Что свайп может сделать у конкретного контакта: действие без данных превращается
 * в [SwipeAction.NONE], и направление не включается. Фолбэка на другое действие нет:
 * пользователь просил звонок, а не письмо.
 */
internal fun SwipeAction.availableWith(
    canCall: Boolean,
    canSms: Boolean,
    canEmail: Boolean,
): SwipeAction =
    when (this) {
        SwipeAction.CALL -> if (canCall) SwipeAction.CALL else SwipeAction.NONE
        SwipeAction.SMS -> if (canSms) SwipeAction.SMS else SwipeAction.NONE
        SwipeAction.EMAIL -> if (canEmail) SwipeAction.EMAIL else SwipeAction.NONE
        SwipeAction.NONE -> SwipeAction.NONE
    }
