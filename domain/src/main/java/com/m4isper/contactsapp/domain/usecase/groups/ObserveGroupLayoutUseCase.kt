package com.m4isper.contactsapp.domain.usecase.groups

import com.m4isper.contactsapp.domain.model.group.GroupLayout
import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository
import kotlinx.coroutines.flow.Flow

/** Текущая раскладка групп: порядок и закрепление. */
class ObserveGroupLayoutUseCase(
    private val repository: GroupLayoutRepository,
) {
    operator fun invoke(): Flow<GroupLayout> = repository.layout
}
