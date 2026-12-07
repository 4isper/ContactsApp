package com.m4isper.contactsapp.data.repository

import com.m4isper.contactsapp.data.datasource.ContactSummariesDataSource
import com.m4isper.contactsapp.domain.model.contact.ContactSummary
import com.m4isper.contactsapp.domain.repository.ContactSummariesReader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ContactSummariesRepositoryImpl(
    private val dataSource: ContactSummariesDataSource,
) : ContactSummariesReader {
    override suspend fun getContactSummaries(ids: Set<Long>): List<ContactSummary> =
        dataSource.loadContactSummaries(ids)
}
