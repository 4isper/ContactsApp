package com.m4isper.contactsapp.presentation.settings

import android.app.Application
import android.view.View
import com.m4isper.contactsapp.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Каждая переведённая локаль действительно рендерит строки: обёртка языка
 * применяется к контексту, а заголовок настроек не остаётся английским.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppLocalesSmokeTest {
    private fun application(): Application = RuntimeEnvironment.getApplication() as Application

    @Test
    fun `every shipped locale renders its own settings title`() {
        val translated =
            mapOf(
                "ru" to "Настройки",
                "es" to "Ajustes",
                "de" to "Einstellungen",
                "fr" to "Paramètres",
                "pt-BR" to "Configurações",
                "it" to "Impostazioni",
                "pl" to "Ustawienia",
                "uk" to "Налаштування",
                "tr" to "Ayarlar",
                "zh-CN" to "设置",
                "ja" to "設定",
                "ko" to "설정",
                "ar" to "الإعدادات",
                "hi" to "सेटिंग",
                "in" to "Setelan",
                "nl" to "Instellingen",
                "sv" to "Inställningar",
                "cs" to "Nastavení",
                "ro" to "Setări",
                "el" to "Ρυθμίσεις",
                "iw" to "הגדרות",
                "vi" to "Cài đặt",
                "th" to "การตั้งค่า",
                "bn" to "সেটিংস",
                "fa" to "تنظیمات",
                "nb" to "Innstillinger",
                "da" to "Indstillinger",
                "fi" to "Asetukset",
                "hu" to "Beállítások",
                "sk" to "Nastavenia",
                "bg" to "Настройки",
                "hr" to "Postavke",
                "ca" to "Configuració",
                "zh-TW" to "設定",
                "ur" to "ترتیبات",
                "ms" to "Tetapan",
                "fil" to "Mga setting",
                "ta" to "அமைப்புகள்",
                "te" to "సెట్టింగ్‌లు",
                "ka" to "Პარამეტრები",
                "hy" to "Կարգավորումներ",
                "kk" to "Параметрлер",
                "az" to "Parametrlər",
                "sw" to "Mipangilio",
                "af" to "Instellings",
                "sl" to "Nastavitve",
                "et" to "Seaded",
                "lv" to "Iestatījumi",
                "lt" to "Nustatymai",
                "is" to "Stillingar",
                "ga" to "Socruithe",
                "cy" to "Gosodiadau",
                "eu" to "Ezarpenak",
                "gl" to "Configuración",
                "sr" to "Подешавања",
                "bs" to "Postavke",
                "mk" to "Поставки",
                "sq" to "Cilësimet",
                "mt" to "Settings",
                "km" to "ការកំណត់",
                "lo" to "ການຕັ້ງຄ່າ",
                "my" to "ဆက်တင်များ",
                "ne" to "सेटिङहरू",
                "si" to "සැකසීම්",
                "pa" to "ਸੈਟਿੰਗਾਂ",
            )

        translated.forEach { (tag, title) ->
            SharedPrefsAppLanguageStore(application()).language = tag

            val wrapped = application().withAppLanguage()

            assertEquals("locale $tag", title, wrapped.getString(R.string.settings_title))
            assertEquals("locale $tag", title, wrapped.getString(R.string.settings_menu))
        }
    }

    @Test
    fun `right-to-left locales switch the layout direction`() {
        // Арабский, иврит и персидский пишутся справа налево: обёртка должна это учитывать.
        listOf("ar", "iw", "fa", "ur").forEach { tag ->
            SharedPrefsAppLanguageStore(application()).language = tag

            val wrapped = application().withAppLanguage()

            assertEquals(
                "locale $tag",
                View.LAYOUT_DIRECTION_RTL,
                wrapped.resources.configuration.layoutDirection,
            )
        }
    }

    @Test
    fun `plural rules resolve for every shipped locale`() {
        listOf(
            "ru",
            "es",
            "de",
            "fr",
            "pt-BR",
            "it",
            "pl",
            "uk",
            "tr",
            "zh-CN",
            "ja",
            "ko",
            "ar",
            "hi",
            "in",
            "nl",
            "sv",
            "cs",
            "ro",
            "el",
            "iw",
            "vi",
            "th",
            "bn",
            "fa",
            "nb",
            "da",
            "fi",
            "hu",
            "sk",
            "bg",
            "hr",
            "ca",
            "zh-TW",
            "ur",
            "ms",
            "fil",
            "ta",
            "te",
            "ka",
            "hy",
            "kk",
            "az",
            "sw",
            "af",
            "sl",
            "et",
            "lv",
            "lt",
            "is",
            "ga",
            "cy",
            "eu",
            "gl",
            "sr",
            "bs",
            "mk",
            "sq",
            "mt",
            "km",
            "lo",
            "my",
            "ne",
            "si",
            "pa",
        ).forEach { tag ->
            SharedPrefsAppLanguageStore(application()).language = tag

            val wrapped = application().withAppLanguage()
            val one = wrapped.resources.getQuantityString(R.plurals.settings_reminder_lead_value, 1, 1)
            val other = wrapped.resources.getQuantityString(R.plurals.settings_reminder_lead_value, 5, 5)

            assertNotEquals("locale $tag", "", one)
            assertNotEquals("locale $tag", "", other)
        }
    }
}
