package com.m4isper.contactsapp.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.settings.SwipeAction
import com.m4isper.contactsapp.ui.theme.BrandIcons

/** Действия свайпа по карточке контакта: от начала и от конца строки. */
data class SwipeActions(
    val start: SwipeAction = SwipeAction.DEFAULT_START,
    val end: SwipeAction = SwipeAction.DEFAULT_END,
)

/**
 * Действия по направлению жеста: [left] — свайп влево, [right] — свайп вправо.
 * Это направления пальца, а не стороны, где появляется панель: панель всегда
 * открывается с противоположного края.
 */
data class SwipeSides(
    val left: SwipeAction,
    val right: SwipeAction,
    /** Правый край строки — это край «начало»: в LTR да, в RTL нет. */
    val rightIsStart: Boolean,
)

/**
 * Свайп-действия из настроек. Задаются один раз в корне приложения: списки читают
 * их отсюда, чтобы не протаскивать два параметра через каждый уровень.
 */
val LocalSwipeActions = staticCompositionLocalOf { SwipeActions() }

/**
 * Раскладывает края по направлениям жеста. В LTR свайп вправо ведёт от начала
 * к концу, в RTL — наоборот, поэтому края зеркалятся.
 */
internal fun SwipeActions.sides(rtl: Boolean): SwipeSides =
    if (rtl) {
        SwipeSides(left = start, right = end, rightIsStart = false)
    } else {
        SwipeSides(left = end, right = start, rightIsStart = true)
    }

/** Подпись действия: та же, что в меню быстрых действий и в листе настроек. */
@StringRes
internal fun SwipeAction.labelRes(): Int =
    when (this) {
        SwipeAction.CALL -> R.string.action_call
        SwipeAction.SMS -> R.string.action_send_sms
        SwipeAction.EMAIL -> R.string.action_send_email
        SwipeAction.NONE -> R.string.settings_swipe_none
    }

/** Иконка действия; у выключенного направления её нет. */
internal fun SwipeAction.icon(): ImageVector? =
    when (this) {
        SwipeAction.CALL -> BrandIcons.Call
        SwipeAction.SMS -> BrandIcons.Message
        SwipeAction.EMAIL -> Icons.Filled.Email
        SwipeAction.NONE -> null
    }

/** Акцент подсветки: тот же цвет, что у панели под карточкой в списке. */
@Composable
internal fun SwipeAction.accentColor(): Color =
    when (this) {
        SwipeAction.CALL -> MaterialTheme.colorScheme.primary
        SwipeAction.SMS -> MaterialTheme.colorScheme.tertiary
        SwipeAction.EMAIL -> MaterialTheme.colorScheme.secondary
        SwipeAction.NONE -> MaterialTheme.colorScheme.onSurfaceVariant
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
