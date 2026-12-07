package com.m4isper.contactsapp.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import com.m4isper.contactsapp.domain.model.settings.NameOrder

/**
 * Порядок частей имени для показа. Задаётся один раз в корне приложения
 * из настроек; карточки, детали и пикеры читают его отсюда, чтобы не
 * расходиться в формате.
 */
val LocalNameOrder = staticCompositionLocalOf { NameOrder.SYSTEM }
