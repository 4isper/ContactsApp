package com.m4isper.contactsapp.data.datasource

import com.m4isper.contactsapp.domain.model.group.GroupStyle
import kotlinx.coroutines.flow.Flow

/** Локальное хранилище оформления групп. */
interface GroupStyleDataSource {
    val styles: Flow<Map<String, GroupStyle>>

    suspend fun setStyle(
        key: String,
        style: GroupStyle?,
    )
}
