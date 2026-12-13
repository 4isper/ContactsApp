package com.m4isper.contactsapp.domain.contacts

import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.domain.model.contact.normalizeContactText
import com.m4isper.contactsapp.domain.model.settings.ContactSortOrder
import com.m4isper.contactsapp.domain.model.settings.NameOrder

private const val RECENTLY_ADDED_GROUP = '#'

/** Синтетический ключ закреплённой секции избранного; не буква, поэтому не попадает в fast scroller. */
const val FAVORITES_GROUP = '★'

/**
 * Ключ сортировки: полное имя, фамилия или компания. Для недавних контактов
 * ключ не важен, поэтому используется имя — как безопасный fallback.
 *
 * Для сортировки по имени ключ берётся из имени в выбранном порядке отображения:
 * иначе буквенные секции не совпадали бы с тем, что видно в строке.
 */
fun contactSortKey(
    contact: ContactDetails,
    sortOrder: ContactSortOrder,
    nameOrder: NameOrder = NameOrder.SYSTEM,
): String =
    when (sortOrder) {
        ContactSortOrder.BY_NAME,
        ContactSortOrder.BY_NAME_DESC,
        ContactSortOrder.RECENTLY_ADDED,
        -> contact.displayName(nameOrder)
        ContactSortOrder.BY_FAMILY ->
            contact.nameParts
                ?.family
                ?.takeIf { it.isNotBlank() }
                ?: contact.name
        ContactSortOrder.BY_COMPANY ->
            contact.organization
                ?.company
                ?.takeIf { it.isNotBlank() }
                ?: contact.name
    }

/** Сортировка контактов с учётом направления; одинаковые ключи упорядочены по имени. */
fun sortContacts(
    contacts: List<ContactDetails>,
    sortOrder: ContactSortOrder,
    nameOrder: NameOrder = NameOrder.SYSTEM,
): List<ContactDetails> {
    val key: (ContactDetails) -> String = {
        normalizeContactText(contactSortKey(it, sortOrder, nameOrder))
    }
    val name: (ContactDetails) -> String = {
        normalizeContactText(it.displayName(nameOrder))
    }
    val comparator =
        when (sortOrder) {
            ContactSortOrder.BY_NAME_DESC ->
                compareByDescending(key).thenByDescending(name)
            ContactSortOrder.RECENTLY_ADDED ->
                compareByDescending<ContactDetails> { it.lastUpdated ?: Long.MIN_VALUE }
                    .thenBy(name)
            else -> compareBy(key).thenBy(name)
        }
    return contacts.sortedWith(comparator)
}

/**
 * Контакты без имени отбрасываются. Для обычных сортировок список группируется
 * по первой букве ключа, для «сначала новые» — остаётся плоским.
 */
fun groupContactsByFirstLetter(
    contacts: List<ContactDetails>,
    sortOrder: ContactSortOrder = ContactSortOrder.BY_NAME,
    nameOrder: NameOrder = NameOrder.SYSTEM,
): Map<Char, List<ContactDetails>> {
    val sorted = sortContacts(contacts.filter { it.name.isNotBlank() }, sortOrder, nameOrder)
    return when {
        sorted.isEmpty() -> emptyMap()
        sortOrder == ContactSortOrder.RECENTLY_ADDED -> mapOf(RECENTLY_ADDED_GROUP to sorted)
        else ->
            sorted
                .groupBy {
                    val first = normalizeContactText(contactSortKey(it, sortOrder, nameOrder)).first().uppercaseChar()
                    if (first.isLetter()) first else '#'
                }.let { grouped ->
                    if (sortOrder == ContactSortOrder.BY_NAME_DESC) {
                        grouped.toSortedMap(compareByDescending { it })
                    } else {
                        grouped.toSortedMap()
                    }
                }
    }
}

/**
 * Группирует список, при необходимости вынося избранные контакты в отдельную
 * секцию сверху. Остальные контакты сохраняют обычную буквенную группировку.
 */
fun groupContactsWithPinnedFavorites(
    contacts: List<ContactDetails>,
    favorites: Set<Long>,
    sortOrder: ContactSortOrder,
    pinFavorites: Boolean,
    nameOrder: NameOrder = NameOrder.SYSTEM,
): Map<Char, List<ContactDetails>> {
    if (!pinFavorites) return groupContactsByFirstLetter(contacts, sortOrder, nameOrder)
    val named = contacts.filter { it.name.isNotBlank() }
    val favoriteContacts = named.filter { it.contactId in favorites }
    val otherContacts = named.filterNot { it.contactId in favorites }
    val grouped = linkedMapOf<Char, List<ContactDetails>>()
    if (favoriteContacts.isNotEmpty()) {
        grouped[FAVORITES_GROUP] = sortContacts(favoriteContacts, sortOrder, nameOrder)
    }
    grouped.putAll(groupContactsByFirstLetter(otherContacts, sortOrder, nameOrder))
    return grouped
}

/** Индекс первого элемента (sticky-заголовка) каждой буквы в LazyColumn. */
fun letterIndices(grouped: Map<Char, List<ContactDetails>>): Map<Char, Int> {
    var index = 0
    return buildMap {
        grouped.forEach { (letter, group) ->
            put(letter, index)
            index += 1 + group.size
        }
    }
}
