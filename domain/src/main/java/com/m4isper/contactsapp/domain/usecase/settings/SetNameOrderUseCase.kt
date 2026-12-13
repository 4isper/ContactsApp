package com.m4isper.contactsapp.domain.usecase.settings

import com.m4isper.contactsapp.domain.model.settings.NameOrder
import com.m4isper.contactsapp.domain.repository.settings.ListSettings

class SetNameOrderUseCase(
    private val repository: ListSettings,
) {
    suspend operator fun invoke(order: NameOrder) = repository.setNameOrder(order)
}
