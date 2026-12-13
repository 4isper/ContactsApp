package com.m4isper.contactsapp.domain.usecase.groups

import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.group.styleKey
import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository

/** Скрывает группу из фильтров или возвращает её обратно. */
class SetGroupHiddenUseCase(
    private val repository: GroupLayoutRepository,
) {
    suspend operator fun invoke(
        group: ContactGroup,
        hidden: Boolean,
    ) = repository.setHidden(group.styleKey(), hidden)
}
