package com.m4isper.contactsapp.domain.repository

import com.m4isper.contactsapp.domain.model.group.GroupStyle
import kotlinx.coroutines.flow.Flow

/** Локальное оформление групп: цвет и иконка, по ключу [com.m4isper.contactsapp.domain.model.group.styleKey]. */
interface GroupStyleRepository {
    val styles: Flow<Map<String, GroupStyle>>

    /** Сохраняет оформление; `null` убирает метку. */
    suspend fun setStyle(
        key: String,
        style: GroupStyle?,
    )
}
