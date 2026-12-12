package com.m4isper.contactsapp.domain.model.group

import com.m4isper.contactsapp.domain.model.contact.ContactGroup

/**
 * Локальный порядок групп. Провайдер контактов его не умеет, как и цвет с иконкой.
 * Верхние группы в списке — те, что пользователь оставил наверху.
 */
data class GroupLayout(
    val order: List<String> = emptyList(),
    /** Группы, скрытые из фильтров: в телефонной книге они остаются. */
    val hidden: Set<String> = emptySet(),
    /** Закреплённые группы всегда идут первыми, внутри зоны — в сохранённом порядке. */
    val pinned: Set<String> = emptySet(),
) {
    val isEmpty: Boolean
        get() = order.isEmpty() && hidden.isEmpty() && pinned.isEmpty()
}

/**
 * Применяет сохранённый порядок: известные ключи идут в своей последовательности,
 * незнакомые (новые группы) остаются в конце в исходном порядке.
 */
fun <T> List<T>.sortedByLayout(
    layout: GroupLayout,
    keyOf: (T) -> String,
): List<T> {
    if (layout.isEmpty) return this
    val position = layout.order.withIndex().associate { (index, key) -> key to index }
    return sortedWith(
        compareBy<T> { keyOf(it) !in layout.pinned }
            .thenBy { position[keyOf(it)] ?: Int.MAX_VALUE },
    )
}

/** Порядок групп: ключ — аккаунт и название, как у стиля. */
fun List<ContactGroup>.applyLayout(layout: GroupLayout): List<ContactGroup> =
    sortedByLayout(layout) { it.styleKey() }
