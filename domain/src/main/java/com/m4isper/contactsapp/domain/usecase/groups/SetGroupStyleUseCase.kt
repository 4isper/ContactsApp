package com.m4isper.contactsapp.domain.usecase.groups

import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.domain.model.group.styleKey
import com.m4isper.contactsapp.domain.repository.GroupStyleRepository

/** Сохраняет оформление группы; `null` убирает метку. */
class SetGroupStyleUseCase(
    private val repository: GroupStyleRepository,
) {
    suspend operator fun invoke(
        group: ContactGroup,
        style: GroupStyle?,
    ) = repository.setStyle(group.styleKey(), style)
}
