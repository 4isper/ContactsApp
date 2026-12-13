package com.m4isper.contactsapp

import android.Manifest
import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.CommonDataKinds.Im
import android.provider.ContactsContract.CommonDataKinds.Nickname
import android.provider.ContactsContract.CommonDataKinds.Note
import android.provider.ContactsContract.CommonDataKinds.Organization
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.Photo
import android.provider.ContactsContract.CommonDataKinds.Relation
import android.provider.ContactsContract.CommonDataKinds.SipAddress
import android.provider.ContactsContract.CommonDataKinds.StructuredName
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.CommonDataKinds.Website
import android.provider.ContactsContract.Data
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Не тест, а фикстура для ручного осмотра: кладёт в провайдер контакт со всеми полями
 * и фото. Запускается только с аргументом `demoContact=true`, чтобы обычный прогон
 * `connectedDebugAndroidTest` не оставлял данные на устройстве.
 *
 * ```
 * ./gradlew :app:connectedDebugAndroidTest \
 *   -Pandroid.testInstrumentationRunnerArguments.class=com.m4isper.contactsapp.DemoContactFixtureTest \
 *   -Pandroid.testInstrumentationRunnerArguments.demoContact=true
 * ```
 */
@RunWith(AndroidJUnit4::class)
class DemoContactFixtureTest {
    @get:Rule
    val permissions: GrantPermissionRule =
        GrantPermissionRule.grant(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
        )

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun createDemoContact() {
        assumeTrue(InstrumentationRegistry.getArguments().getString(ARG_DEMO) == "true")

        deletePreviousRun()
        val rawId = insertRawContact()
        val photo =
            InstrumentationRegistry
                .getInstrumentation()
                .context
                .assets
                .open(PHOTO_ASSET)
                .use { it.readBytes() }
        insertFields(rawId, photo)
        val contactId = contactIdOf(rawId)
        println("DEMO_CONTACT_ID=$contactId")

        assertTrue("Контакт не создался", contactId > 0)
    }

    /** Повторный запуск не должен плодить дубликаты демо-контакта. */
    private fun deletePreviousRun() {
        val ids = mutableListOf<Long>()
        context.contentResolver
            .query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(ContactsContract.Contacts._ID),
                "${ContactsContract.Contacts.DISPLAY_NAME} = ?",
                arrayOf(DISPLAY_NAME),
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) ids += cursor.getLong(0)
            }
        ids.forEach { id ->
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, id)
            context.contentResolver.delete(uri, null, null)
        }
    }

    private fun insertRawContact(): Long {
        val uri =
            requireNotNull(
                context.contentResolver.insert(
                    ContactsContract.RawContacts.CONTENT_URI,
                    ContentValues().apply {
                        putNull(ContactsContract.RawContacts.ACCOUNT_TYPE)
                        putNull(ContactsContract.RawContacts.ACCOUNT_NAME)
                    },
                ),
            )
        return requireNotNull(uri.lastPathSegment).toLong()
    }

    @Suppress("LongMethod") // Фикстура: все поля контакта в одном месте, так проще сверять с UI.
    private fun insertFields(
        rawId: Long,
        photo: ByteArray,
    ) {
        val operations =
            listOf(
                data(
                    rawId,
                    StructuredName.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(StructuredName.PREFIX, "Dr.")
                        put(StructuredName.GIVEN_NAME, "Anna")
                        put(StructuredName.MIDDLE_NAME, "Sergeevna")
                        put(StructuredName.FAMILY_NAME, "Ivanova")
                        put(StructuredName.SUFFIX, "PhD")
                        put(StructuredName.DISPLAY_NAME, DISPLAY_NAME)
                    },
                ),
                data(
                    rawId,
                    Nickname.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Nickname.TYPE, Nickname.TYPE_DEFAULT)
                        put(Nickname.NAME, "Annie")
                    },
                ),
                data(
                    rawId,
                    Organization.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Organization.TYPE, Organization.TYPE_WORK)
                        put(Organization.COMPANY, "Nebula Labs")
                        put(Organization.TITLE, "Product Designer")
                        put(Organization.DEPARTMENT, "Design")
                        put(Organization.JOB_DESCRIPTION, "Contacts app and design system")
                        put(Organization.OFFICE_LOCATION, "Berlin")
                    },
                ),
                phone(rawId, Phone.TYPE_MOBILE, "+7 999 123-45-67", primary = true),
                phone(rawId, Phone.TYPE_WORK, "+7 495 765-43-21"),
                phone(rawId, Phone.TYPE_HOME, "+7 812 111-22-33"),
                email(rawId, Email.TYPE_WORK, "anna@nebulalabs.dev", primary = true),
                email(rawId, Email.TYPE_HOME, "anna.ivanova@example.com"),
                data(
                    rawId,
                    StructuredPostal.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(StructuredPostal.TYPE, StructuredPostal.TYPE_HOME)
                        put(StructuredPostal.STREET, "Tverskaya 7")
                        put(StructuredPostal.CITY, "Moscow")
                        put(StructuredPostal.REGION, "Moscow")
                        put(StructuredPostal.POSTCODE, "125009")
                        put(StructuredPostal.COUNTRY, "Russia")
                        put(StructuredPostal.FORMATTED_ADDRESS, "Tverskaya 7, Moscow, 125009, Russia")
                    },
                ),
                data(
                    rawId,
                    StructuredPostal.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(StructuredPostal.TYPE, StructuredPostal.TYPE_WORK)
                        put(StructuredPostal.STREET, "Unter den Linden 5")
                        put(StructuredPostal.CITY, "Berlin")
                        put(StructuredPostal.POSTCODE, "10117")
                        put(StructuredPostal.COUNTRY, "Germany")
                        put(StructuredPostal.FORMATTED_ADDRESS, "Unter den Linden 5, 10117 Berlin, Germany")
                    },
                ),
                data(
                    rawId,
                    Website.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Website.TYPE, Website.TYPE_HOMEPAGE)
                        put(Website.URL, "https://anna.design")
                    },
                ),
                data(
                    rawId,
                    Website.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Website.TYPE, Website.TYPE_BLOG)
                        put(Website.URL, "https://blog.anna.design")
                    },
                ),
                data(
                    rawId,
                    Im.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Im.PROTOCOL, Im.PROTOCOL_CUSTOM)
                        put(Im.CUSTOM_PROTOCOL, "Telegram")
                        put(Im.DATA, "@anna_design")
                        put(Im.TYPE, Im.TYPE_OTHER)
                    },
                ),
                data(
                    rawId,
                    SipAddress.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(SipAddress.TYPE, SipAddress.TYPE_WORK)
                        put(SipAddress.SIP_ADDRESS, "sip:anna@nebulalabs.dev")
                    },
                ),
                data(
                    rawId,
                    Event.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Event.TYPE, Event.TYPE_BIRTHDAY)
                        put(Event.START_DATE, "1991-06-14")
                    },
                ),
                data(
                    rawId,
                    Event.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Event.TYPE, Event.TYPE_ANNIVERSARY)
                        put(Event.START_DATE, "2019-09-21")
                    },
                ),
                data(
                    rawId,
                    Relation.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(Relation.TYPE, Relation.TYPE_BROTHER)
                        put(Relation.NAME, "Ivan Ivanov")
                    },
                ),
                data(
                    rawId,
                    Note.CONTENT_ITEM_TYPE,
                    ContentValues().apply {
                        put(
                            Note.NOTE,
                            "Дизайнер в Nebula Labs.\n" +
                                "Любит горные лыжи и specialty coffee.\n" +
                                "Код домофона: 4821.",
                        )
                    },
                ),
                data(
                    rawId,
                    Photo.CONTENT_ITEM_TYPE,
                    ContentValues().apply { put(Photo.PHOTO, photo) },
                ),
            )

        context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ArrayList(operations))
    }

    private fun phone(
        rawId: Long,
        type: Int,
        number: String,
        primary: Boolean = false,
    ): ContentProviderOperation =
        data(
            rawId,
            Phone.CONTENT_ITEM_TYPE,
            ContentValues().apply {
                put(Phone.TYPE, type)
                put(Phone.NUMBER, number)
                if (primary) put(Phone.IS_PRIMARY, 1)
            },
        )

    private fun email(
        rawId: Long,
        type: Int,
        address: String,
        primary: Boolean = false,
    ): ContentProviderOperation =
        data(
            rawId,
            Email.CONTENT_ITEM_TYPE,
            ContentValues().apply {
                put(Email.TYPE, type)
                put(Email.ADDRESS, address)
                if (primary) put(Email.IS_PRIMARY, 1)
            },
        )

    private fun data(
        rawId: Long,
        mimeType: String,
        values: ContentValues,
    ): ContentProviderOperation =
        ContentProviderOperation
            .newInsert(Data.CONTENT_URI)
            .withValues(
                ContentValues(values).apply {
                    put(Data.RAW_CONTACT_ID, rawId)
                    put(Data.MIMETYPE, mimeType)
                },
            ).build()

    private fun contactIdOf(rawId: Long): Long {
        val cursor =
            requireNotNull(
                context.contentResolver.query(
                    ContactsContract.RawContacts.CONTENT_URI,
                    arrayOf(ContactsContract.RawContacts.CONTACT_ID),
                    "${ContactsContract.RawContacts._ID}=?",
                    arrayOf(rawId.toString()),
                    null,
                ),
            )
        return cursor.use {
            check(it.moveToFirst())
            it.getLong(0)
        }
    }

    private companion object {
        const val ARG_DEMO = "demoContact"
        const val PHOTO_ASSET = "demo_contact.jpg"
        const val DISPLAY_NAME = "Anna Ivanova"
    }
}
