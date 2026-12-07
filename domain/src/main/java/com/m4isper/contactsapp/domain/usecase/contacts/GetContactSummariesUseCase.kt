package com.m4isper.contactsapp.domain.usecase.contacts

import com.m4isper.contactsapp.domain.model.contact.ContactSummary
import com.m4isper.contactsapp.domain.repository.ContactSummariesReader

/** Лёгкие карточки пачкой: список и виджет не делают запрос на каждый контакт. */
class GetContactSummariesUseCase(
    private val reader: ContactSummariesReader,
) {
    suspend operator fun invoke(ids: Set<Long>): List<ContactSummary> = reader.getContactSummaries(ids)
}
