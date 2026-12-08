package com.m4isper.contactsapp.data.repository

import com.m4isper.contactsapp.data.datasource.ContactSummariesDataSource
import com.m4isper.contactsapp.domain.model.contact.ContactSummary
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ContactSummariesRepositoryImplTest {
    @Test
    fun `summaries are loaded from the data source in one call`() =
        runBlocking {
            val expected =
                listOf(
                    ContactSummary(contactId = 7, name = "Anna", phone = "111", email = null),
                    ContactSummary(contactId = 8, name = "Bob", phone = null, email = "bob@example.com"),
                )
            var requested: Set<Long>? = null
            val dataSource =
                object : ContactSummariesDataSource {
                    override suspend fun loadContactSummaries(ids: Set<Long>): List<ContactSummary> {
                        requested = ids
                        return expected
                    }
                }

            val result = ContactSummariesRepositoryImpl(dataSource).getContactSummaries(setOf(7L, 8L))

            assertEquals(setOf(7L, 8L), requested)
            assertEquals(expected, result)
        }
}
