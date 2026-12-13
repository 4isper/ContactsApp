package com.m4isper.contactsapp.domain.usecase.groups

import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.domain.repository.GroupStyleRepository
import kotlinx.coroutines.flow.Flow

/** Оформление всех групп: ключ стиля → цвет и иконка. */
class ObserveGroupStylesUseCase(
    private val repository: GroupStyleRepository,
) {
    operator fun invoke(): Flow<Map<String, GroupStyle>> = repository.styles
}
