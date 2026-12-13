package com.m4isper.contactsapp.domain.repository

import com.m4isper.contactsapp.domain.model.contact.ContactSummary

/**
 * Пачка лёгких карточек для списков и виджета: им не нужен полный контакт
 * на каждую строку. Отдельный порт, чтобы не расширять [ContactsReader]
 * и не заставлять все его реализации перегружать ленивый путь.
 */
interface ContactSummariesReader {
    suspend fun getContactSummaries(ids: Set<Long>): List<ContactSummary>
}
