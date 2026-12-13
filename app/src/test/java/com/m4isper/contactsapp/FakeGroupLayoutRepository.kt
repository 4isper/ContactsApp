package com.m4isper.contactsapp

import com.m4isper.contactsapp.domain.model.group.GroupLayout
import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Фейк порядка групп: in-memory состояние и запись сохранённых порядков. */
class FakeGroupLayoutRepository(
    initial: GroupLayout = GroupLayout(),
) : GroupLayoutRepository {
    private val state = MutableStateFlow(initial)

    override val layout: StateFlow<GroupLayout> = state

    val savedOrders = mutableListOf<List<String>>()

    val savedHidden = mutableListOf<Pair<String, Boolean>>()
    val savedPinned = mutableListOf<Pair<String, Boolean>>()

    override suspend fun setOrder(order: List<String>) {
        savedOrders += order
        state.value = state.value.copy(order = order)
    }

    override suspend fun setPinned(
        key: String,
        pinned: Boolean,
    ) {
        savedPinned += key to pinned
        state.value =
            state.value.copy(
                pinned = if (pinned) state.value.pinned + key else state.value.pinned - key,
            )
    }

    override suspend fun setHidden(
        key: String,
        hidden: Boolean,
    ) {
        savedHidden += key to hidden
        state.value =
            state.value.copy(
                hidden = if (hidden) state.value.hidden + key else state.value.hidden - key,
            )
    }
}
