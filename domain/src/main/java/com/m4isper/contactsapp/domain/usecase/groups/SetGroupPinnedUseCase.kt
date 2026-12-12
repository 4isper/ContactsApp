package com.m4isper.contactsapp.domain.usecase.groups

import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.group.styleKey
import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository

/** Закрепляет группу наверху или снимает закрепление. */
class SetGroupPinnedUseCase(
    private val repository: GroupLayoutRepository,
) {
    suspend operator fun invoke(
        group: ContactGroup,
        pinned: Boolean,
    ) = repository.setPinned(group.styleKey(), pinned)
}
