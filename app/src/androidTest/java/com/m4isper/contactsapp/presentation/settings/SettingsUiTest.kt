package com.m4isper.contactsapp.presentation.settings

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.m4isper.contactsapp.FakeAndroidRepository
import com.m4isper.contactsapp.FakeSettingsRepository
import com.m4isper.contactsapp.NoopSystemAppLanguage
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.data.security.Pbkdf2PinHasher
import com.m4isper.contactsapp.domain.model.settings.AppSettings
import com.m4isper.contactsapp.domain.model.settings.ContactSortOrder
import com.m4isper.contactsapp.domain.model.settings.ListDensity
import com.m4isper.contactsapp.domain.model.settings.ReminderTime
import com.m4isper.contactsapp.domain.model.settings.ThemeMode
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactAccountsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.SetDefaultContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.settings.ObserveSettingsUseCase
import com.m4isper.contactsapp.domain.usecase.settings.ResetSettingsUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetAppLanguageUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetAppLockBiometricsUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetAppLockUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetDynamicColorUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetFavoritesFirstUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetListDensityUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetNameOrderUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetRemindersUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSecureWindowUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetShowPhotosUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSortOrderUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSwipeEndActionUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSwipeStartActionUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetThemeModeUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetWidgetHideNumbersUseCase
import com.m4isper.contactsapp.presentation.reminders.BirthdayReminderScheduler
import com.m4isper.contactsapp.presentation.settings.AppLanguageCoordinator
import com.m4isper.contactsapp.presentation.settings.ReminderSettingsCoordinator
import com.m4isper.contactsapp.presentation.settings.SettingsResetCoordinator
import com.m4isper.contactsapp.presentation.settings.SharedPrefsAppLanguageStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(AndroidJUnit4::class)
class SettingsUiTest {
    @get:Rule
    val compose = createComposeRule()

    private fun viewModel(repository: FakeSettingsRepository) =
        SettingsViewModel(
            observeSettingsUseCase = ObserveSettingsUseCase(repository),
            setThemeModeUseCase = SetThemeModeUseCase(repository),
            setSortOrderUseCase = SetSortOrderUseCase(repository),
            setNameOrderUseCase = SetNameOrderUseCase(repository),
            setListDensityUseCase = SetListDensityUseCase(repository),
            setFavoritesFirstUseCase = SetFavoritesFirstUseCase(repository),
            setSwipeStartActionUseCase = SetSwipeStartActionUseCase(repository),
            setSwipeEndActionUseCase = SetSwipeEndActionUseCase(repository),
            setDefaultContactAccountUseCase = SetDefaultContactAccountUseCase(repository),
            getContactAccountsUseCase = GetContactAccountsUseCase(FakeAndroidRepository()),
            setDynamicColorUseCase = SetDynamicColorUseCase(repository),
            setShowPhotosUseCase = SetShowPhotosUseCase(repository),
            setWidgetHideNumbersUseCase = SetWidgetHideNumbersUseCase(repository),
            setAppLockUseCase = SetAppLockUseCase(repository, Pbkdf2PinHasher()),
            pinHasher = Pbkdf2PinHasher(),
            setAppLockBiometricsUseCase = SetAppLockBiometricsUseCase(repository),
            setSecureWindowUseCase = SetSecureWindowUseCase(repository),
            reset =
                SettingsResetCoordinator(
                    resetSettings = ResetSettingsUseCase(repository),
                    languageStore =
                        SharedPrefsAppLanguageStore(
                            InstrumentationRegistry.getInstrumentation().targetContext,
                        ),
                    system = NoopSystemAppLanguage(),
                    reminders =
                        ReminderSettingsCoordinator(
                            setReminders = SetRemindersUseCase(repository),
                            readSettings = ObserveSettingsUseCase(repository),
                            scheduler =
                                BirthdayReminderScheduler(
                                    InstrumentationRegistry.getInstrumentation().targetContext,
                                ),
                        ),
                ),
            reminders =
                ReminderSettingsCoordinator(
                    setReminders = SetRemindersUseCase(repository),
                    readSettings = ObserveSettingsUseCase(repository),
                    scheduler =
                        BirthdayReminderScheduler(
                            InstrumentationRegistry.getInstrumentation().targetContext,
                        ),
                ),
            language =
                AppLanguageCoordinator(
                    setLanguage = SetAppLanguageUseCase(repository),
                    languageStore =
                        SharedPrefsAppLanguageStore(
                            InstrumentationRegistry.getInstrumentation().targetContext,
                        ),
                    system = NoopSystemAppLanguage(),
                ),
        )

    private fun string(
        resId: Int,
        vararg args: Any,
    ): String =
        InstrumentationRegistry
            .getInstrumentation()
            .targetContext
            .getString(resId, *args)

    /** Раздел напоминаний показывает строки только при реально доставляемых уведомлениях. */
    private fun grantPostNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName,
            Manifest.permission.POST_NOTIFICATIONS,
        )
    }

    @Test
    fun languageRowOpensTheLanguageScreen() {
        val opened = AtomicBoolean(false)
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = { opened.set(true) },
                onLicensesClicked = {},
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        compose.onNodeWithTag("settings_language").performScrollTo().performClick()

        assertEquals(true, opened.get())
    }

    @Test
    fun languageScreenOffersEveryShippedLanguage() {
        compose.setContent {
            LanguageScreen(onBack = {}, viewModel = viewModel(FakeSettingsRepository()))
        }

        // Карточка со списком прокручивается целиком: каждый язык должен доехать до экрана.
        listOf(
            "language_system",
            "language_en",
            "language_ru",
            "language_es",
            "language_de",
            "language_fr",
            "language_pt-BR",
            "language_it",
            "language_pl",
            "language_uk",
            "language_tr",
            "language_zh-CN",
            "language_ja",
            "language_ko",
            "language_ar",
            "language_hi",
            "language_in",
            "language_nl",
            "language_sv",
            "language_cs",
            "language_ro",
            "language_el",
            "language_iw",
            "language_vi",
            "language_th",
            "language_bn",
            "language_fa",
            "language_nb",
            "language_da",
            "language_fi",
            "language_hu",
            "language_sk",
            "language_bg",
            "language_hr",
            "language_ca",
            "language_zh-TW",
            "language_ur",
            "language_ms",
            "language_fil",
            "language_ta",
            "language_te",
            "language_ka",
            "language_hy",
            "language_kk",
            "language_az",
            "language_sw",
            "language_af",
            "language_sl",
            "language_et",
            "language_lv",
            "language_lt",
            "language_is",
            "language_ga",
            "language_cy",
            "language_eu",
            "language_gl",
            "language_sr",
            "language_bs",
            "language_mk",
            "language_sq",
            "language_mt",
            "language_km",
            "language_lo",
            "language_my",
            "language_ne",
            "language_si",
            "language_pa",
            "language_be",
            "language_ky",
            "language_uz",
            "language_tg",
            "language_tk",
            "language_mn",
            "language_oc",
            "language_lb",
            "language_sah",
            "language_cv",
            "language_am",
            "language_ha",
            "language_yo",
            "language_ig",
            "language_zu",
            "language_xh",
            "language_st",
            "language_tn",
            "language_ts",
            "language_ss",
            "language_ve",
            "language_so",
            "language_om",
            "language_ti",
            "language_rw",
            "language_rn",
            "language_ee",
            "language_ak",
            "language_wo",
            "language_ff",
            "language_lg",
            "language_gn",
            "language_qu",
            "language_haw",
            "language_sm",
            "language_to",
            "language_fj",
            "language_mi",
            "language_iu",
            "language_kl",
            "language_ceb",
            "language_jv",
            "language_su",
            "language_tet",
            "language_ban",
            "language_gu",
            "language_kn",
            "language_ml",
            "language_mr",
            "language_or",
            "language_as",
            "language_sa",
            "language_mai",
            "language_dv",
            "language_ps",
            "language_ug",
            "language_sd",
            "language_shn",
            "language_bo",
            "language_dz",
            "language_ab",
            "language_ace",
            "language_ach",
            "language_aa",
            "language_alz",
            "language_av",
            "language_awa",
            "language_ay",
            "language_bal",
            "language_bm",
            "language_bci",
            "language_ba",
            "language_btx",
            "language_bts",
            "language_bbc",
            "language_bem",
            "language_bew",
            "language_bho",
            "language_bik",
            "language_br",
            "language_bua",
            "language_yue",
            "language_ch",
            "language_ce",
            "language_ny",
            "language_chk",
            "language_co",
            "language_crh",
            "language_crh-Latn",
            "language_fa-AF",
            "language_din",
            "language_doi",
            "language_dov",
            "language_dyu",
            "language_eo",
            "language_fo",
            "language_fon",
            "language_fr-CA",
            "language_fy",
            "language_fur",
            "language_gaa",
            "language_ht",
            "language_cnh",
            "language_hil",
            "language_hmn",
            "language_hrx",
            "language_iba",
            "language_ilo",
            "language_iu-Latn",
            "language_jam",
            "language_kac",
            "language_kr",
            "language_pam",
            "language_kha",
            "language_cgg",
            "language_kg",
            "language_ktu",
            "language_trp",
            "language_kv",
            "language_gom",
            "language_kri",
            "language_ku",
            "language_ckb",
            "language_ltg",
            "language_la",
            "language_lij",
            "language_li",
            "language_ln",
            "language_lmo",
            "language_luo",
            "language_mad",
            "language_mak",
            "language_mg",
            "language_ms-Arab",
            "language_mam",
            "language_gv",
            "language_mh",
            "language_mwr",
            "language_mfe",
            "language_chm",
            "language_mni-Mtei",
            "language_min",
            "language_lus",
            "language_nhe",
            "language_ndc-ZW",
            "language_nr",
            "language_new",
            "language_bm-Nkoo",
            "language_nus",
            "language_os",
            "language_pag",
            "language_pap",
            "language_pt-PT",
            "language_pa-Arab",
            "language_kek",
            "language_rom",
            "language_se",
            "language_sg",
            "language_sat-Latn",
            "language_sat",
            "language_gd",
            "language_nso",
            "language_crs",
            "language_sn",
            "language_scn",
            "language_szl",
            "language_sus",
            "language_ty",
            "language_ber-Latn",
            "language_ber",
            "language_tt",
            "language_tiv",
            "language_tpi",
            "language_lua",
            "language_tcy",
            "language_tum",
            "language_tyv",
            "language_udm",
            "language_vec",
            "language_war",
            "language_ji",
            "language_yua",
            "language_zap",
        ).forEach { tag ->
            compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun languageScreenFiltersByQuery() {
        compose.setContent {
            LanguageScreen(onBack = {}, viewModel = viewModel(FakeSettingsRepository()))
        }

        // Ищем и по названию на языке интерфейса (English), и по коду: «deu» ловит Deutsch.
        compose.onNodeWithTag("search_field").performClick().performTextInput("deu")

        compose.onNodeWithTag("language_de").assertIsDisplayed()
        compose.onNodeWithTag("language_en").assertDoesNotExist()
        compose.onNodeWithTag("language_ru").assertDoesNotExist()
    }

    @Test
    fun languageScreenShowsEmptyStateWhenNothingMatches() {
        compose.setContent {
            LanguageScreen(onBack = {}, viewModel = viewModel(FakeSettingsRepository()))
        }

        compose.onNodeWithTag("search_field").performClick().performTextInput("zzz")

        compose.onNodeWithTag("language_de").assertDoesNotExist()
        compose.onNodeWithText(string(R.string.language_search_empty, "zzz")).assertIsDisplayed()
    }

    @Test
    fun languageScreenAppliesThePickedLanguage() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            LanguageScreen(onBack = {}, viewModel = viewModel(repository))
        }

        compose.onNodeWithTag("language_de").performScrollTo().performClick()
        compose.waitForIdle()

        assertEquals(listOf("de"), repository.languages)
        // Выбор языка живёт в общих настройках: тест не должен оставлять его соседям.
        SharedPrefsAppLanguageStore(
            InstrumentationRegistry.getInstrumentation().targetContext,
        ).language = ""
    }

    @Test
    fun reminderTimeRowOpensSheetAndSavesThePickedTime() {
        // Время нестандартное: подтверждение должно сохранить именно выбор, а не дефолт.
        val repository =
            FakeSettingsRepository(
                AppSettings(remindersEnabled = true, reminderTime = ReminderTime(14, 30)),
            )
        grantPostNotifications()
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("reminder_time").performScrollTo().performClick()
        compose.onNodeWithTag("reminder_time_sheet").assertIsDisplayed()
        compose.onNodeWithTag("reminder_time_done").performClick()

        compose.waitUntil(timeoutMillis = 5_000) { repository.reminderValues.isNotEmpty() }
        val (enabled, _, time) = repository.reminderValues.single()
        assertEquals(true, enabled)
        assertEquals(ReminderTime(14, 30), time)
        compose.onNodeWithTag("reminder_time_sheet").assertDoesNotExist()
    }

    @Test
    fun showsStoredSettingsAsCurrentValues() {
        val repository =
            FakeSettingsRepository(
                AppSettings(
                    themeMode = ThemeMode.DARK,
                    sortOrder = ContactSortOrder.BY_FAMILY,
                    listDensity = ListDensity.COMPACT,
                    favoritesFirst = false,
                ),
            )
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose
            .onNodeWithTag(
                "settings_theme_value",
                useUnmergedTree = true,
            ).assertTextEquals(string(R.string.settings_theme_dark))
        // Свёрнутая строка читается TalkBack целиком: название и текущее значение.
        compose.onNodeWithTag("settings_theme").assertTextContains(string(R.string.settings_theme_dark))
        compose
            .onNodeWithTag(
                "settings_sort_value",
                useUnmergedTree = true,
            ).assertTextEquals(string(R.string.settings_sort_by_family))
        compose
            .onNodeWithTag(
                "settings_density_value",
                useUnmergedTree = true,
            ).assertTextEquals(string(R.string.settings_density_compact))
        compose
            .onNodeWithTag(
                "settings_language_value",
                useUnmergedTree = true,
            ).performScrollTo()
            .assertTextEquals(string(R.string.settings_language_system))
        compose.onNodeWithTag("favorites_first_switch").assertIsOff()

        // Вариант в листе выбора помечен выбранным, когда лист открыт.
        compose.onNodeWithTag("settings_theme").performClick()
        compose.onNodeWithTag("theme_DARK").assertIsSelected()
    }

    @Test
    fun aSwipeActionIsChosenOnTheSwipeScreen() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            SwipeActionsScreen(
                onBack = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("settings_swipe_right").performScrollTo().performClick()
        compose.onNodeWithTag("swipe_right_EMAIL").performClick()

        compose
            .onNodeWithTag("settings_swipe_right_value", useUnmergedTree = true)
            .assertTextEquals(string(R.string.action_send_email))
    }

    @Test
    fun showsNewSettingsSections() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("settings_language").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("settings_sort").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("settings_swipe_actions").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("dynamic_color_switch").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("show_photos_switch").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("favorites_first_switch").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("app_lock_switch").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("secure_window_switch").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("app_version").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("settings_licenses").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("reset_settings_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun appLockStateHiddenWhileLockIsOff() {
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        // Выключенный переключатель уже говорит «выключено»: строка состояния не нужна.
        compose.onNodeWithTag("app_lock_state").assertDoesNotExist()
    }

    @Test
    fun togglingNewSwitchesPersistsThem() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("dynamic_color_switch").performScrollTo().performClick()
        compose.onNodeWithTag("show_photos_switch").performScrollTo().performClick()
        compose.onNodeWithTag("secure_window_switch").performScrollTo().performClick()

        compose.waitUntil(timeoutMillis = 5_000) {
            repository.secureWindowValues.isNotEmpty()
        }
        assertEquals(listOf(false), repository.dynamicColorValues)
        assertEquals(listOf(false), repository.showPhotosValues)
        assertEquals(listOf(true), repository.secureWindowValues)
    }

    private fun tapPinKeys(vararg digits: Int) {
        digits.forEach { digit ->
            compose
                .onNodeWithTag("app_lock_key_$digit")
                .performScrollTo()
                .performClick()
        }
    }

    /** Ждёт появления узла: сверка PIN считается в фоне и занимает время. */
    private fun awaitTag(tag: String) {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun appLockAsksForPinBeforeEnabling() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("app_lock_switch").performScrollTo().performClick()

        compose.onNodeWithTag("app_lock_pin_dialog").assertIsDisplayed()
        // Шаг 1: код и галочка; шаг 2: повтор сверяется сам на последней цифре.
        tapPinKeys(1, 2, 3, 4)
        compose.onNodeWithTag("app_lock_setup_next").performClick()
        tapPinKeys(1, 2, 3, 4)

        compose.waitUntil(timeoutMillis = 5_000) { repository.appLocks.isNotEmpty() }
        val (enabled, _, length) = repository.appLocks.single()
        assertEquals(true, enabled)
        assertEquals(4, length)
    }

    @Test
    fun selectingOptionsPersistsThem() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        // Два нажатия на настройку: строка, затем вариант в листе.
        compose.onNodeWithTag("settings_theme").performClick()
        compose.onNodeWithTag("theme_LIGHT").performClick()
        compose.onNodeWithTag("settings_sort").performScrollTo().performClick()
        compose.onNodeWithTag("sort_BY_FAMILY").performClick()
        compose.onNodeWithTag("settings_density").performScrollTo().performClick()
        compose.onNodeWithTag("density_COMPACT").performClick()
        compose.onNodeWithTag("favorites_first_switch").performScrollTo().performClick()

        compose.waitUntil(timeoutMillis = 5_000) {
            repository.themeModes.isNotEmpty() &&
                repository.sortOrders.isNotEmpty() &&
                repository.densities.isNotEmpty() &&
                repository.favoritesFirstValues.isNotEmpty()
        }
        assertEquals(listOf(ThemeMode.LIGHT), repository.themeModes)
        assertEquals(listOf(ContactSortOrder.BY_FAMILY), repository.sortOrders)
        assertEquals(listOf(ListDensity.COMPACT), repository.densities)
        assertEquals(listOf(false), repository.favoritesFirstValues)

        compose
            .onNodeWithTag(
                "settings_theme_value",
                useUnmergedTree = true,
            ).assertTextEquals(string(R.string.settings_theme_light))
        compose
            .onNodeWithTag(
                "settings_sort_value",
                useUnmergedTree = true,
            ).assertTextEquals(string(R.string.settings_sort_by_family))
        compose
            .onNodeWithTag(
                "settings_density_value",
                useUnmergedTree = true,
            ).assertTextEquals(string(R.string.settings_density_compact))
    }

    @Test
    fun resetSitsInDangerZoneAndAsksForConfirmation() {
        val repository = FakeSettingsRepository()
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("reset_settings_button").performScrollTo().performClick()

        compose.onNodeWithTag("confirm_reset_settings").assertIsDisplayed()
        compose.onNodeWithTag("confirm_reset_settings").performClick()
        compose.waitUntil(timeoutMillis = 5_000) { repository.resetCalled }
    }

    @Test
    fun appLockStateShowsEnabledAndOffersChangePin() {
        val repository =
            FakeSettingsRepository(
                AppSettings(
                    appLockEnabled = true,
                    appLockPinHash = Pbkdf2PinHasher().hash("1234"),
                    appLockPinLength = 4,
                ),
            )
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("app_lock_state").performScrollTo()
        compose.onNodeWithTag("app_lock_state").assertTextEquals(string(R.string.settings_app_lock_state_on))
        compose.onNodeWithTag("app_lock_change_pin").performClick()

        // Смена кода начинается с текущего PIN.
        compose.onNodeWithTag("app_lock_verify_dialog").assertIsDisplayed()
        tapPinKeys(1, 2, 3, 4)
        awaitTag("app_lock_pin_dialog")

        tapPinKeys(5, 6, 7, 8)
        compose.onNodeWithTag("app_lock_setup_next").performClick()
        tapPinKeys(5, 6, 7, 8)

        compose.waitUntil(timeoutMillis = 5_000) { repository.appLocks.isNotEmpty() }
        val (enabled, _, length) = repository.appLocks.single()
        assertEquals(true, enabled)
        assertEquals(4, length)
    }

    @Test
    fun changingPinRejectsAWrongCurrentPin() {
        val repository =
            FakeSettingsRepository(
                AppSettings(
                    appLockEnabled = true,
                    appLockPinHash = Pbkdf2PinHasher().hash("1234"),
                    appLockPinLength = 4,
                ),
            )
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(repository),
            )
        }

        compose.onNodeWithTag("app_lock_change_pin").performScrollTo().performClick()
        tapPinKeys(9, 9, 9, 9)

        awaitTag("app_lock_verify_error")
        compose.onNodeWithTag("app_lock_pin_dialog").assertDoesNotExist()
        assertTrue(repository.appLocks.isEmpty())
    }

    @Test
    fun licensesRowOpensTheLicensesScreen() {
        val opened = AtomicBoolean(false)
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = { opened.set(true) },
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        compose.onNodeWithTag("settings_licenses").performScrollTo().performClick()

        assertEquals(true, opened.get())
    }

    @Test
    fun pinSetupReservesRoomForTheIndicator() {
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        compose.onNodeWithTag("app_lock_switch").performScrollTo().performClick()
        compose.onNodeWithTag("app_lock_pin_dialog").assertIsDisplayed()

        // Точки видны ещё до ввода: иначе ряд появляется после первой цифры и двигает пад.
        val dotsHeight =
            compose
                .onNodeWithTag("app_lock_dots")
                .fetchSemanticsNode()
                .size
                .height
        assertTrue(
            "dots row is $dotsHeight px",
            dotsHeight >= with(compose.density) { 14.dp.roundToPx() },
        )
    }

    @Test
    fun aboutSectionLinksToDeveloperAndPrivacyPolicy() {
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        // Подпись называет действие, подпись строки — адрес или сайт.
        compose
            .onNodeWithTag("settings_contact_developer")
            .performScrollTo()
            .assertTextContains("Contact developer")
            .assertTextContains("m4isper@gmail.com")

        compose
            .onNodeWithTag("settings_privacy_policy")
            .performScrollTo()
            .assertTextContains("Privacy policy")
        compose
            .onNodeWithTag("settings_privacy_policy_subtitle", useUnmergedTree = true)
            .assertTextEquals("4isper.github.io")

        // Исходники: лицензия даёт на них право, адрес — подпись строки.
        compose
            .onNodeWithTag("settings_source_code")
            .performScrollTo()
            .assertTextContains("Source code", substring = true)
            .assertTextContains("github.com/4isper/ContactsApp", substring = true)
        compose
            .onNodeWithTag("settings_source_code_subtitle", useUnmergedTree = true)
            .assertTextEquals("github.com/4isper/ContactsApp")

        // Правообладатель и лицензия видны без похода в лист.
        compose
            .onNodeWithTag("app_copyright")
            .performScrollTo()
            .assertTextContains("© 2026 4isper", substring = true)
    }

    @Test
    fun aboutSectionOpensSupportSheetWithBothPlatforms() {
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        // Просьба — одна строка на секцию: площадки выбираются в листе, а не рядом.
        compose
            .onNodeWithTag("settings_support_developer")
            .performScrollTo()
            .assertTextContains(string(R.string.settings_support_developer))
            .performClick()

        compose.onNodeWithTag("settings_support_boosty").assertIsDisplayed()
        compose
            .onNodeWithTag("settings_support_boosty_subtitle", useUnmergedTree = true)
            .assertTextEquals(string(R.string.settings_support_boosty_hint))

        // Вторая площадка отличается от первой подписью, а не только названием.
        compose.onNodeWithTag("settings_support_donationalerts").assertIsDisplayed()
        compose
            .onNodeWithTag("settings_support_donationalerts_subtitle", useUnmergedTree = true)
            .assertTextEquals(string(R.string.settings_support_donationalerts_hint))
    }

    @Test
    fun backButtonHiddenWhenRailIsShown() {
        compose.setContent {
            SettingsScreen(
                onBack = {},
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                showBackButton = false,
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        // На широком окне раздел уже выбран в рейле: стрелка назад дублирует навигацию.
        compose.onNodeWithTag("settings_back_button").assertDoesNotExist()
    }

    @Test
    fun backButtonInvokesCallback() {
        val backPressed = AtomicBoolean(false)
        compose.setContent {
            SettingsScreen(
                onBack = { backPressed.set(true) },
                onWidgetsClicked = {},
                onLanguageClicked = {},
                onLicensesClicked = {},
                viewModel = viewModel(FakeSettingsRepository()),
            )
        }

        compose.onNodeWithTag("settings_back_button").performClick()

        assertEquals(true, backPressed.get())
    }
}
