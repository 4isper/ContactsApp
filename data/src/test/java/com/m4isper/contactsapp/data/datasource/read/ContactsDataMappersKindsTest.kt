package com.m4isper.contactsapp.data.datasource.read

import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.CommonDataKinds.Website
import com.m4isper.contactsapp.data.datasource.ContactsContractLegacy
import com.m4isper.contactsapp.domain.model.contact.AddressKind
import com.m4isper.contactsapp.domain.model.contact.EmailKind
import com.m4isper.contactsapp.domain.model.contact.PhoneKind
import com.m4isper.contactsapp.domain.model.contact.SipKind
import com.m4isper.contactsapp.domain.model.contact.WebsiteKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Типы строк провайдера → доменные виды: unknown всегда падает в OTHER, а не теряется. */
class ContactsDataMappersKindsTest {
    @Test
    fun `phone types map to kinds`() {
        assertEquals(PhoneKind.MOBILE, mapPhoneKind(Phone.TYPE_MOBILE))
        assertEquals(PhoneKind.HOME, mapPhoneKind(Phone.TYPE_HOME))
        assertEquals(PhoneKind.WORK, mapPhoneKind(Phone.TYPE_WORK))
        assertEquals(PhoneKind.WORK_MOBILE, mapPhoneKind(Phone.TYPE_WORK_MOBILE))
        assertEquals(PhoneKind.FAX, mapPhoneKind(Phone.TYPE_FAX_HOME))
        assertEquals(PhoneKind.FAX, mapPhoneKind(Phone.TYPE_FAX_WORK))
        assertEquals(PhoneKind.PAGER, mapPhoneKind(Phone.TYPE_PAGER))
        assertEquals(PhoneKind.PAGER, mapPhoneKind(Phone.TYPE_WORK_PAGER))
        assertEquals(PhoneKind.CALLBACK, mapPhoneKind(Phone.TYPE_CALLBACK))
        assertEquals(PhoneKind.COMPANY_MAIN, mapPhoneKind(Phone.TYPE_COMPANY_MAIN))
        assertEquals(PhoneKind.OTHER, mapPhoneKind(Phone.TYPE_OTHER))
        assertEquals(PhoneKind.OTHER, mapPhoneKind(UNKNOWN_TYPE))
    }

    @Test
    fun `email types map to kinds`() {
        assertEquals(EmailKind.HOME, mapEmailKind(Email.TYPE_HOME))
        assertEquals(EmailKind.WORK, mapEmailKind(Email.TYPE_WORK))
        assertEquals(EmailKind.MOBILE, mapEmailKind(Email.TYPE_MOBILE))
        assertEquals(EmailKind.OTHER, mapEmailKind(Email.TYPE_OTHER))
        assertEquals(EmailKind.OTHER, mapEmailKind(UNKNOWN_TYPE))
    }

    @Test
    fun `website types map to kinds`() {
        assertEquals(WebsiteKind.HOMEPAGE, mapWebsiteKind(Website.TYPE_HOMEPAGE))
        assertEquals(WebsiteKind.HOME, mapWebsiteKind(Website.TYPE_HOME))
        assertEquals(WebsiteKind.WORK, mapWebsiteKind(Website.TYPE_WORK))
        assertEquals(WebsiteKind.BLOG, mapWebsiteKind(Website.TYPE_BLOG))
        assertEquals(WebsiteKind.PROFILE, mapWebsiteKind(Website.TYPE_PROFILE))
        assertEquals(WebsiteKind.FTP, mapWebsiteKind(Website.TYPE_FTP))
        assertEquals(WebsiteKind.OTHER, mapWebsiteKind(Website.TYPE_OTHER))
        assertEquals(WebsiteKind.OTHER, mapWebsiteKind(UNKNOWN_TYPE))
    }

    @Test
    fun `sip types map to kinds`() {
        assertEquals(SipKind.HOME, mapSipKind(ContactsContractLegacy.Sip.TYPE_HOME))
        assertEquals(SipKind.WORK, mapSipKind(ContactsContractLegacy.Sip.TYPE_WORK))
        assertEquals(SipKind.OTHER, mapSipKind(ContactsContractLegacy.Sip.TYPE_OTHER))
        assertEquals(SipKind.OTHER, mapSipKind(UNKNOWN_TYPE))
    }

    @Test
    fun `address types map to kinds`() {
        assertEquals(AddressKind.HOME, mapAddressKind(StructuredPostal.TYPE_HOME))
        assertEquals(AddressKind.WORK, mapAddressKind(StructuredPostal.TYPE_WORK))
        assertEquals(AddressKind.OTHER, mapAddressKind(StructuredPostal.TYPE_OTHER))
        assertEquals(AddressKind.OTHER, mapAddressKind(UNKNOWN_TYPE))
    }

    @Test
    fun `custom label is kept only for the custom type`() {
        val customType = Phone.TYPE_CUSTOM

        assertEquals("гараж", customLabelOf(type = customType, label = "гараж", customType = customType))
        assertNull(customLabelOf(type = Phone.TYPE_HOME, label = "гараж", customType = customType))
        assertNull(customLabelOf(type = customType, label = "  ", customType = customType))
        assertNull(customLabelOf(type = customType, label = null, customType = customType))
    }

    private companion object {
        const val UNKNOWN_TYPE = 999
    }
}
