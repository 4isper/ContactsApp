package com.m4isper.contactsapp

import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.domain.repository.GroupStyleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Фейк хранилища оформления групп: in-memory карта и запись вызовов. */
class FakeGroupStyleRepository(
    initial: Map<String, GroupStyle> = emptyMap(),
) : GroupStyleRepository {
    private val state = MutableStateFlow(initial)

    override val styles: StateFlow<Map<String, GroupStyle>> = state

    val saved = mutableListOf<Pair<String, GroupStyle?>>()

    override suspend fun setStyle(
        key: String,
        style: GroupStyle?,
    ) {
        saved += key to style
        state.value = if (style == null) state.value - key else state.value + (key to style)
    }
}
