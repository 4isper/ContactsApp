package com.m4isper.contactsapp.domain.contacts

import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.domain.model.contact.NameParts
import com.m4isper.contactsapp.domain.model.settings.NameOrder

/**
 * Имя для показа: переставляет части структурированного имени, не трогая
 * модель контакта. Провайдер отдаёт готовую строку в своём порядке, поэтому
 * без структурированных частей (компания, «плоское» имя) возвращаем её как есть.
 */
fun formatContactName(
    name: String,
    parts: NameParts?,
    order: NameOrder,
): String {
    if (order == NameOrder.SYSTEM || parts == null) return name
    return composeOrderedName(parts, order).ifBlank { name }
}

/** Имя контакта в выбранном порядке отображения. */
fun ContactDetails.displayName(order: NameOrder): String = formatContactName(name, nameParts, order)

/** Части по порядку; пустая строка — структурированного имени нет. */
private fun composeOrderedName(
    parts: NameParts,
    order: NameOrder,
): String {
    val given = parts.given.trim()
    val family = parts.family.trim()
    if (given.isEmpty() && family.isEmpty()) return ""
    // Приставка читается перед именем в обоих порядках, суффикс — всегда в хвосте.
    val ordered =
        when (order) {
            NameOrder.FAMILY_FIRST -> listOf(parts.prefix, family, given, parts.middle, parts.suffix)
            else -> listOf(parts.prefix, given, parts.middle, family, parts.suffix)
        }
    return ordered
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" ")
}
