package com.m4isper.contactsapp.domain.contacts

import com.m4isper.contactsapp.domain.model.contact.normalizePhoneDigits

/**
 * Диапазоны совпадения для подсветки в строке. Считаются по видимой строке, а не
 * по нормализованной копии: индексы должны попадать в исходный текст как есть.
 */
fun textMatchRanges(
    text: String,
    query: String,
): List<IntRange> {
    val needle = query.trim()
    if (needle.isEmpty() || needle.length > text.length) return emptyList()
    val ranges = mutableListOf<IntRange>()
    var index = text.indexOf(needle, ignoreCase = true)
    while (index >= 0) {
        ranges += index until index + needle.length
        index = text.indexOf(needle, index + needle.length, ignoreCase = true)
    }
    return ranges
}

/**
 * Совпадение по цифрам номера: запрос ищется в цифрах строки, затем диапазон
 * переносится на форматированный текст, чтобы подсветить «(921) 0», а не «9210».
 */
fun digitMatchRanges(
    text: String,
    digits: String,
): List<IntRange> {
    val needle = normalizePhoneDigits(digits)
    if (needle.isEmpty()) return emptyList()
    val positions = text.indices.filter { text[it].isDigit() }
    val haystack = positions.map { text[it] }.joinToString("")
    val ranges = mutableListOf<IntRange>()
    var index = haystack.indexOf(needle)
    while (index >= 0) {
        val first = positions[index]
        val last = positions[index + needle.length - 1]
        ranges += first..last
        index = haystack.indexOf(needle, index + needle.length)
    }
    return ranges
}
