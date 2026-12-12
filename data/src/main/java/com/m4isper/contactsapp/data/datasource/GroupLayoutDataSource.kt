package com.m4isper.contactsapp.data.datasource

import com.m4isper.contactsapp.domain.model.group.GroupLayout
import kotlinx.coroutines.flow.Flow

/** Локальный порядок групп. */
interface GroupLayoutDataSource {
    val layout: Flow<GroupLayout>

    suspend fun setOrder(order: List<String>)

    suspend fun setPinned(
        key: String,
        pinned: Boolean,
    )

    suspend fun setHidden(
        key: String,
        hidden: Boolean,
    )
}
