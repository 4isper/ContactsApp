package com.m4isper.contactsapp.data.datasource

import com.m4isper.contactsapp.domain.model.contact.ContactSummary

/** Пачка лёгких карточек одним-двумя запросами вместо запроса на контакт. */
interface ContactSummariesDataSource {
    suspend fun loadContactSummaries(ids: Set<Long>): List<ContactSummary>
}
