package com.m4isper.contactsapp.data.vcard

import com.m4isper.contactsapp.domain.model.contact.AddressKind
import com.m4isper.contactsapp.domain.model.contact.Birthday
import com.m4isper.contactsapp.domain.model.contact.EmailKind
import com.m4isper.contactsapp.domain.model.contact.ImProtocol
import com.m4isper.contactsapp.domain.model.contact.InstantMessage
import com.m4isper.contactsapp.domain.model.contact.PhoneKind
import com.m4isper.contactsapp.domain.model.contact.SipKind
import com.m4isper.contactsapp.domain.model.contact.WebsiteKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Таблицы соответствия между доменными видами и токенами vCard.
 * Ошибка здесь тихо меняет тип поля при экспорте или импорте, поэтому
 * проверяется каждый вид, а не только популярные.
 */
class VCardKindMappingsTest {
    @Test
    fun `every website kind has a stable vcard type`() {
        assertEquals("HOME", vcardWebsiteType(WebsiteKind.HOME))
        assertEquals("WORK", vcardWebsiteType(WebsiteKind.WORK))
        assertEquals("BLOG", vcardWebsiteType(WebsiteKind.BLOG))
        assertEquals("PROFILE", vcardWebsiteType(WebsiteKind.PROFILE))
        assertEquals("FTP", vcardWebsiteType(WebsiteKind.FTP))
        assertEquals("OTHER", vcardWebsiteType(WebsiteKind.OTHER))
        assertNull(vcardWebsiteType(WebsiteKind.HOMEPAGE))
    }

    @Test
    fun `every sip kind has a stable vcard type`() {
        assertEquals("HOME", vcardSipType(SipKind.HOME))
        assertEquals("WORK", vcardSipType(SipKind.WORK))
        assertEquals("OTHER", vcardSipType(SipKind.OTHER))
    }

    @Test
    fun `im service names cover every protocol`() {
        assertEquals("AIM", vcardImService(im(ImProtocol.AIM)))
        assertEquals("MSN", vcardImService(im(ImProtocol.MSN)))
        assertEquals("Yahoo", vcardImService(im(ImProtocol.YAHOO)))
        assertEquals("Skype", vcardImService(im(ImProtocol.SKYPE)))
        assertEquals("QQ", vcardImService(im(ImProtocol.QQ)))
        assertEquals("Google Talk", vcardImService(im(ImProtocol.GOOGLE_TALK)))
        assertEquals("ICQ", vcardImService(im(ImProtocol.ICQ)))
        assertEquals("Jabber", vcardImService(im(ImProtocol.JABBER)))
        assertEquals("Custom", vcardImService(im(ImProtocol.CUSTOM)))
    }

    @Test
    fun `custom im protocol is written instead of the default name`() {
        assertEquals(
            "Matrix",
            vcardImService(InstantMessage(address = "m", protocol = ImProtocol.CUSTOM, customProtocol = "Matrix")),
        )
        assertEquals(
            "Custom",
            vcardImService(InstantMessage(address = "m", protocol = ImProtocol.CUSTOM, customProtocol = "  ")),
        )
    }

    @Test
    fun `address kind prefers work then home`() {
        assertEquals(AddressKind.WORK, addressKindOfVCard(setOf("WORK", "HOME")))
        assertEquals(AddressKind.HOME, addressKindOfVCard(setOf("HOME")))
        assertEquals(AddressKind.OTHER, addressKindOfVCard(emptySet()))
        assertEquals(AddressKind.OTHER, addressKindOfVCard(setOf("OTHER")))
    }

    @Test
    fun `birthday accepts full yearless and dashed dates`() {
        assertEquals(Birthday(day = 4, month = 5, year = 1990), birthdayFromVCard("1990-05-04"))
        assertEquals(Birthday(day = 4, month = 5, year = 1990), birthdayFromVCard("19900504"))
        assertEquals(Birthday(day = 4, month = 5, year = 1990), birthdayFromVCard("1990-05-04T10:00:00"))
        assertEquals(Birthday(day = 4, month = 5, year = null), birthdayFromVCard("--05-04"))
        assertEquals(Birthday(day = 4, month = 5, year = null), birthdayFromVCard("--0504"))
        assertEquals(Birthday(day = 4, month = 5, year = null), birthdayFromVCard("05-04"))
    }

    @Test
    fun `birthday rejects malformed values and impossible dates`() {
        assertNull(birthdayFromVCard("1990"))
        assertNull(birthdayFromVCard("not a date"))
        assertNull(birthdayFromVCard("1990-13-04"))
        assertNull(birthdayFromVCard("1990-05-40"))
        assertNull(birthdayFromVCard("0000-00-00"))
    }

    @Test
    fun `quoted printable decodes hex escapes in the requested charset`() {
        assertEquals("café", decodeQuotedPrintable("caf=C3=A9"))
        assertEquals("plain text", decodeQuotedPrintable("plain text"))
        assertEquals("line=4", decodeQuotedPrintable("line=4"))
        assertEquals("café", decodeQuotedPrintable("caf=E9", Charsets.ISO_8859_1))
    }

    @Test
    fun `instant message takes protocol from the service parameter`() {
        assertEquals(
            ImProtocol.SKYPE,
            instantMessageFromVCard(service = "Skype", address = "user").protocol,
        )
        assertEquals(
            ImProtocol.GOOGLE_TALK,
            instantMessageFromVCard(service = "googletalk", address = "user").protocol,
        )
    }

    @Test
    fun `instant message falls back to the address scheme`() {
        val jabber = instantMessageFromVCard(service = null, address = "xmpp:user@example.com")

        assertEquals(ImProtocol.JABBER, jabber.protocol)
        assertEquals("xmpp:user@example.com", jabber.address)
    }

    @Test
    fun `unknown service or scheme becomes a custom protocol`() {
        val byService = instantMessageFromVCard(service = "Matrix", address = "user")

        assertEquals(ImProtocol.CUSTOM, byService.protocol)
        assertEquals("Matrix", byService.customProtocol)

        val byScheme = instantMessageFromVCard(service = null, address = "matrix:user")

        assertEquals(ImProtocol.CUSTOM, byScheme.protocol)
        assertEquals("matrix", byScheme.customProtocol)

        val plain = instantMessageFromVCard(service = null, address = "user")

        assertEquals(ImProtocol.CUSTOM, plain.protocol)
        assertNull(plain.customProtocol)
    }

    @Test
    fun `every phone label maps to a kind or stays custom`() {
        assertEquals(PhoneKind.MOBILE, phoneKindOfVCardLabel("mobile"))
        assertEquals(PhoneKind.MOBILE, phoneKindOfVCardLabel("Cell"))
        assertEquals(PhoneKind.HOME, phoneKindOfVCardLabel("HOME"))
        assertEquals(PhoneKind.WORK, phoneKindOfVCardLabel("work"))
        assertEquals(PhoneKind.WORK_MOBILE, phoneKindOfVCardLabel("work mobile"))
        assertEquals(PhoneKind.WORK_MOBILE, phoneKindOfVCardLabel("work cell"))
        assertEquals(PhoneKind.FAX, phoneKindOfVCardLabel("fax"))
        assertEquals(PhoneKind.PAGER, phoneKindOfVCardLabel("pager"))
        assertEquals(PhoneKind.CALLBACK, phoneKindOfVCardLabel("callback"))
        assertEquals(PhoneKind.COMPANY_MAIN, phoneKindOfVCardLabel("company main"))
        assertNull(phoneKindOfVCardLabel("main"))
    }

    @Test
    fun `email website sip and address labels map to their kinds`() {
        assertEquals(EmailKind.HOME, emailKindOfVCardLabel("home"))
        assertEquals(EmailKind.WORK, emailKindOfVCardLabel("Work"))
        assertEquals(EmailKind.MOBILE, emailKindOfVCardLabel("cell"))
        assertNull(emailKindOfVCardLabel("other"))

        assertEquals(WebsiteKind.HOME, websiteKindOfVCardLabel("home"))
        assertEquals(WebsiteKind.WORK, websiteKindOfVCardLabel("work"))
        assertEquals(WebsiteKind.HOMEPAGE, websiteKindOfVCardLabel("homepage"))
        assertEquals(WebsiteKind.BLOG, websiteKindOfVCardLabel("blog"))
        assertEquals(WebsiteKind.PROFILE, websiteKindOfVCardLabel("profile"))
        assertEquals(WebsiteKind.FTP, websiteKindOfVCardLabel("ftp"))
        assertNull(websiteKindOfVCardLabel("portfolio"))

        assertEquals(SipKind.HOME, sipKindOfVCardLabel("home"))
        assertEquals(SipKind.WORK, sipKindOfVCardLabel("work"))
        assertNull(sipKindOfVCardLabel("other"))

        assertEquals(AddressKind.HOME, addressKindOfVCardLabel("home"))
        assertEquals(AddressKind.WORK, addressKindOfVCardLabel("Work"))
        assertNull(addressKindOfVCardLabel("other"))
    }

    private fun im(protocol: ImProtocol) = InstantMessage(address = "user", protocol = protocol)
}
