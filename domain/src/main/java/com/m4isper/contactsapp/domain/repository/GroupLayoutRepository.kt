package com.m4isper.contactsapp.domain.repository

import com.m4isper.contactsapp.domain.model.group.GroupLayout
import kotlinx.coroutines.flow.Flow

/** Локальный порядок групп. */
interface GroupLayoutRepository {
    val layout: Flow<GroupLayout>

    /** Сохраняет новый порядок целиком (ключи в нужной последовательности). */
    suspend fun setOrder(order: List<String>)

    /** Закрепляет группу наверху или снимает закрепление. */
    suspend fun setPinned(
        key: String,
        pinned: Boolean,
    )

    /** Скрывает группу из фильтров или возвращает её обратно. */
    suspend fun setHidden(
        key: String,
        hidden: Boolean,
    )
}
