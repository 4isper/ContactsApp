package com.m4isper.contactsapp.domain.usecase.groups

import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository

/** Сохраняет новый порядок групп целиком. */
class SetGroupOrderUseCase(
    private val repository: GroupLayoutRepository,
) {
    suspend operator fun invoke(order: List<String>) = repository.setOrder(order)
}
