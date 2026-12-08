package com.m4isper.contactsapp.data.datasource.write.contacts

import com.m4isper.contactsapp.data.datasource.read.ContactRows
import com.m4isper.contactsapp.data.datasource.read.ExistingAddress
import com.m4isper.contactsapp.data.datasource.read.ExistingEmail
import com.m4isper.contactsapp.data.datasource.read.ExistingSipAddress
import com.m4isper.contactsapp.data.datasource.read.ExistingWebsite
import com.m4isper.contactsapp.domain.model.contact.ContactForm
import com.m4isper.contactsapp.domain.model.contact.EditableAddress
import com.m4isper.contactsapp.domain.model.contact.EditableEmail
import com.m4isper.contactsapp.domain.model.contact.EditableSipAddress
import com.m4isper.contactsapp.domain.model.contact.EditableWebsite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Diff строк формы и существующих data-строк для всех списков, кроме телефонов:
 * новая строка вставляется, строка с rowId обновляется, пропавшая — удаляется.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContactsListOperationsDiffTest {
    @Test
    fun `new email address and website are inserted`() {
        val form =
            ContactForm(
                emails = listOf(EditableEmail(address = "anna@example.com")),
                websites = listOf(EditableWebsite(url = "https://example.com")),
            )

        val emails = emailListOperations(rawContactId = 1, rows = ContactRows(), form = form)
        val websites = websiteListOperations(rawContactId = 1, rows = ContactRows(), form = form)

        assertEquals(1, emails.size)
        assertTrue(emails.single().isInsert)
        assertEquals(1, websites.size)
        assertTrue(websites.single().isInsert)
    }

    @Test
    fun `blank rows are not written`() {
        val form =
            ContactForm(
                emails = listOf(EditableEmail(address = "  ")),
                websites = listOf(EditableWebsite(url = "")),
                sipAddresses = listOf(EditableSipAddress(address = "")),
                addresses = listOf(EditableAddress(address = "", city = "")),
            )

        assertTrue(emailListOperations(1, ContactRows(), form).isEmpty())
        assertTrue(websiteListOperations(1, ContactRows(), form).isEmpty())
        assertTrue(sipListOperations(1, ContactRows(), form).isEmpty())
        assertTrue(addressListOperations(1, ContactRows(), form).isEmpty())
    }

    @Test
    fun `existing rows with rowId are updated`() {
        val rows =
            ContactRows(
                emails = listOf(existingEmail(dataId = 10)),
                websites = listOf(existingWebsite(dataId = 11)),
                sipAddresses = listOf(existingSip(dataId = 12)),
                addresses = listOf(existingAddress(dataId = 13)),
            )
        val form =
            ContactForm(
                emails = listOf(EditableEmail(rowId = 10, address = "new@example.com")),
                websites = listOf(EditableWebsite(rowId = 11, url = "https://new.example")),
                sipAddresses = listOf(EditableSipAddress(rowId = 12, address = "sip:new")),
                addresses = listOf(EditableAddress(rowId = 13, address = "New street 1", city = "Kazan")),
            )

        val lists =
            listOf(
                emailListOperations(1, rows, form),
                websiteListOperations(1, rows, form),
                sipListOperations(1, rows, form),
                addressListOperations(1, rows, form),
            )

        lists.forEach { ops ->
            assertEquals(1, ops.size)
            assertTrue(ops.single().isUpdate)
        }
    }

    @Test
    fun `rows missing from the form are deleted`() {
        val rows =
            ContactRows(
                emails = listOf(existingEmail(dataId = 10)),
                websites = listOf(existingWebsite(dataId = 11)),
                sipAddresses = listOf(existingSip(dataId = 12)),
                addresses = listOf(existingAddress(dataId = 13)),
            )

        val lists =
            listOf(
                emailListOperations(1, rows, ContactForm()),
                websiteListOperations(1, rows, ContactForm()),
                sipListOperations(1, rows, ContactForm()),
                addressListOperations(1, rows, ContactForm()),
            )

        lists.forEach { ops ->
            assertEquals(1, ops.size)
            assertTrue(ops.single().isDelete)
        }
    }

    private fun existingEmail(dataId: Long) =
        ExistingEmail(dataId = dataId, rawContactId = 1, address = "old@example.com", type = 1, label = null)

    private fun existingWebsite(dataId: Long) =
        ExistingWebsite(dataId = dataId, rawContactId = 1, url = "https://old.example")

    private fun existingSip(dataId: Long) =
        ExistingSipAddress(dataId = dataId, rawContactId = 1, address = "sip:old", type = 1, label = null)

    private fun existingAddress(dataId: Long) =
        ExistingAddress(dataId = dataId, rawContactId = 1, address = "Old street 1", type = 1, label = null)
}
