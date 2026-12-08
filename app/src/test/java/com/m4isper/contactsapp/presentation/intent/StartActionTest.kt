package com.m4isper.contactsapp.presentation.intent

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

/**
 * Разбор intent, с которым систему запускает приложение: карточка, редактор,
 * выбор контакта, ярлыки и .vcf из другого приложения.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StartActionTest {
    private val resolver get() = RuntimeEnvironment.getApplication().contentResolver
    private val cacheDir get() = RuntimeEnvironment.getApplication().cacheDir

    @Test
    fun `no intent opens the contact list`() {
        assertEquals(StartAction.List, startActionOf(null, resolver))
    }

    @Test
    fun `view of a provider contact uri opens the card`() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.contacts/contacts/7"))

        assertEquals(StartAction.OpenContact(7), startActionOf(intent, resolver))
    }

    @Test
    fun `view of a lookup uri takes the id from the last segment`() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.contacts/lookup/42"))

        assertEquals(StartAction.OpenContact(42), startActionOf(intent, resolver))
    }

    @Test
    fun `view with the contact mime type opens the card even off the provider`() {
        val intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(
                    Uri.parse("content://example.test/people/9"),
                    ContactsContract.Contacts.CONTENT_ITEM_TYPE,
                )

        assertEquals(StartAction.OpenContact(9), startActionOf(intent, resolver))
    }

    @Test
    fun `view of a foreign uri falls back to the list`() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.test/contact"))

        assertEquals(StartAction.List, startActionOf(intent, resolver))
    }

    @Test
    fun `view of a vcard file imports its text`() {
        val file = File(cacheDir, "view.vcf").apply { writeText("BEGIN:VCARD\nEND:VCARD") }
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(Uri.fromFile(file), "text/vcard")

        assertEquals(StartAction.ImportVCard("BEGIN:VCARD\nEND:VCARD"), startActionOf(intent, resolver))
    }

    @Test
    fun `unreadable vcard uri imports empty text instead of crashing`() {
        val intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(Uri.parse("content://missing.test/absent"), "text/x-vcard")

        assertEquals(StartAction.ImportVCard(""), startActionOf(intent, resolver))
    }

    @Test
    fun `edit of a contact uri opens the editor`() {
        val intent = Intent(Intent.ACTION_EDIT, Uri.parse("content://com.android.contacts/contacts/7"))

        assertEquals(StartAction.EditContact(7), startActionOf(intent, resolver))
    }

    @Test
    fun `edit without data falls back to the list`() {
        assertEquals(StartAction.List, startActionOf(Intent(Intent.ACTION_EDIT), resolver))
    }

    @Test
    fun `edit of a foreign uri falls back to the list`() {
        val intent = Intent(Intent.ACTION_EDIT, Uri.parse("https://example.test/contact"))

        assertEquals(StartAction.List, startActionOf(intent, resolver))
    }

    @Test
    fun `insert opens a new contact`() {
        assertEquals(StartAction.NewContact, startActionOf(Intent(Intent.ACTION_INSERT), resolver))
    }

    @Test
    fun `pick shows the contact picker`() {
        assertEquals(StartAction.PickContact, startActionOf(Intent(Intent.ACTION_PICK), resolver))
    }

    @Test
    fun `favorites shortcut opens favorites`() {
        assertEquals(StartAction.ShowFavorites, startActionOf(Intent(ACTION_SHOW_FAVORITES), resolver))
    }

    @Test
    fun `new contact shortcut opens a new contact`() {
        assertEquals(StartAction.NewContact, startActionOf(Intent(ACTION_NEW_CONTACT), resolver))
    }

    @Test
    fun `share of a vcard reads the text extra`() {
        val intent =
            Intent(Intent.ACTION_SEND)
                .setType("text/x-vcard")
                .putExtra(Intent.EXTRA_TEXT, "BEGIN:VCARD\nEND:VCARD")

        assertEquals(StartAction.ImportVCard("BEGIN:VCARD\nEND:VCARD"), startActionOf(intent, resolver))
    }

    @Test
    fun `share of a vcard file reads the stream extra`() {
        val file = File(cacheDir, "shared.vcf").apply { writeText("SHARED") }
        val intent =
            Intent(Intent.ACTION_SEND)
                .setType("text/directory")
                .putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file))

        assertEquals(StartAction.ImportVCard("SHARED"), startActionOf(intent, resolver))
    }

    @Test
    fun `share of plain text is ignored`() {
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "hi")

        assertEquals(StartAction.List, startActionOf(intent, resolver))
    }

    @Test
    fun `unknown action opens the list`() {
        assertEquals(StartAction.List, startActionOf(Intent("com.example.UNKNOWN"), resolver))
    }
}
