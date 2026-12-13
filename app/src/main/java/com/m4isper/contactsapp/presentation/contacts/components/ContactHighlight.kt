package com.m4isper.contactsapp.presentation.contacts.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.m4isper.contactsapp.domain.contacts.digitMatchRanges
import com.m4isper.contactsapp.domain.contacts.textMatchRanges
import com.m4isper.contactsapp.domain.model.contact.ContactDetails

/** Плотность подложки подсветки: заметно, но текст остаётся главным. */
private const val HIGHLIGHT_ALPHA = 0.16f

/** Телефон ищем по цифрам, почту — по тексту: подсветка попадает в то, чем контакт совпал. */
internal fun subtitleMatchRanges(
    contact: ContactDetails,
    subtitle: String,
    query: String,
): List<IntRange> =
    if (contact.phones.isEmpty()) {
        textMatchRanges(subtitle, query)
    } else {
        digitMatchRanges(subtitle, query)
    }

/**
 * Подсветка совпадения: акцентный текст на мягкой подложке того же цвета.
 * Одного цвета мало — primary близок к цвету текста в светлой теме.
 */
internal fun highlighted(
    text: String,
    ranges: List<IntRange>,
    color: Color,
): AnnotatedString {
    if (ranges.isEmpty()) return AnnotatedString(text)
    val style = SpanStyle(color = color, background = color.copy(alpha = HIGHLIGHT_ALPHA))
    return buildAnnotatedString {
        append(text)
        ranges.forEach { range ->
            addStyle(style = style, start = range.first, end = range.last + 1)
        }
    }
}
