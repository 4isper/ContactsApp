package com.m4isper.contactsapp.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m4isper.contactsapp.domain.model.common.AppError
import com.m4isper.contactsapp.domain.model.contact.ContactAccount
import com.m4isper.contactsapp.domain.model.settings.AppSettings
import com.m4isper.contactsapp.domain.model.settings.ContactSortOrder
import com.m4isper.contactsapp.domain.model.settings.ListDensity
import com.m4isper.contactsapp.domain.model.settings.NameOrder
import com.m4isper.contactsapp.domain.model.settings.ReminderTime
import com.m4isper.contactsapp.domain.model.settings.SwipeAction
import com.m4isper.contactsapp.domain.model.settings.ThemeMode
import com.m4isper.contactsapp.domain.security.PinHasher
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactAccountsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.SetDefaultContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.settings.ObserveSettingsUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetAppLockBiometricsUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetAppLockUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetDynamicColorUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetFavoritesFirstUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetListDensityUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetNameOrderUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSecureWindowUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetShowPhotosUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSortOrderUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSwipeEndActionUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetSwipeStartActionUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetThemeModeUseCase
import com.m4isper.contactsapp.domain.usecase.settings.SetWidgetHideNumbersUseCase
import com.m4isper.contactsapp.presentation.common.safeCall
import com.m4isper.contactsapp.presentation.contacts.SUBSCRIBE_TIMEOUT_MILLIS
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SETTINGS_TAG = "SettingsScreen"

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    /** Аккаунты, доступные для новых контактов. */
    val accounts: List<ContactAccount> = emptyList(),
    /** Ошибка настройки: например, будильник напоминания не поставился. */
    val error: AppError? = null,
)

// Подавление осознанное: набор настроек растёт, разбивать по файлам неудобно.
@Suppress("TooManyFunctions") // Осознанно: у экрана настроек есть своя функция на каждую настройку.
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
internal class SettingsViewModel(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val setSortOrderUseCase: SetSortOrderUseCase,
    private val setNameOrderUseCase: SetNameOrderUseCase,
    private val setListDensityUseCase: SetListDensityUseCase,
    private val setFavoritesFirstUseCase: SetFavoritesFirstUseCase,
    private val setSwipeStartActionUseCase: SetSwipeStartActionUseCase,
    private val setSwipeEndActionUseCase: SetSwipeEndActionUseCase,
    private val setDefaultContactAccountUseCase: SetDefaultContactAccountUseCase,
    private val getContactAccountsUseCase: GetContactAccountsUseCase,
    private val setDynamicColorUseCase: SetDynamicColorUseCase,
    private val setShowPhotosUseCase: SetShowPhotosUseCase,
    private val setWidgetHideNumbersUseCase: SetWidgetHideNumbersUseCase,
    private val setAppLockUseCase: SetAppLockUseCase,
    private val pinHasher: PinHasher,
    private val setAppLockBiometricsUseCase: SetAppLockBiometricsUseCase,
    private val setSecureWindowUseCase: SetSecureWindowUseCase,
    private val reset: SettingsResetCoordinator,
    private val reminders: ReminderSettingsCoordinator,
    private val language: AppLanguageCoordinator,
) : ViewModel() {
    private val accountsFlow = MutableStateFlow<List<ContactAccount>>(emptyList())
    private val errorFlow = MutableStateFlow<AppError?>(null)

    val uiState: StateFlow<SettingsUiState> =
        combine(
            observeSettingsUseCase(),
            accountsFlow,
            errorFlow,
        ) { settings, accounts, error ->
            SettingsUiState(settings = settings, accounts = accounts, error = error)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIBE_TIMEOUT_MILLIS),
            initialValue = SettingsUiState(),
        )

    init {
        loadAccounts()
    }

    /** Аккаунты для выбора аккаунта по умолчанию. */
    private fun loadAccounts() {
        viewModelScope.launch {
            safeCall(SETTINGS_TAG, "load accounts failed") {
                accountsFlow.value = getContactAccountsUseCase()
            }.onFailure { failure ->
                accountsFlow.value = listOf(ContactAccount.Local)
            }
        }
    }

    fun onThemeModeSelected(mode: ThemeMode) = update { setThemeModeUseCase(mode) }

    fun onSortOrderSelected(order: ContactSortOrder) = update { setSortOrderUseCase(order) }

    /** Порядок частей имени в списках и карточках. */
    fun onNameOrderSelected(order: NameOrder) = update { setNameOrderUseCase(order) }

    fun onListDensitySelected(density: ListDensity) = update { setListDensityUseCase(density) }

    fun onFavoritesFirstChanged(enabled: Boolean) = update { setFavoritesFirstUseCase(enabled) }

    /** Действие свайпа от начала строки: звонок, СМС, письмо или «нет действия». */
    fun onSwipeStartSelected(action: SwipeAction) = update { setSwipeStartActionUseCase(action) }

    /** Действие свайпа от конца строки. */
    fun onSwipeEndSelected(action: SwipeAction) = update { setSwipeEndActionUseCase(action) }

    /** Аккаунт по умолчанию для новых контактов. */
    fun onDefaultAccountSelected(account: ContactAccount) = update { setDefaultContactAccountUseCase(account) }

    /** Выбрать язык приложения: сохраняем и в настройках, и в общих настройках, и в системе. */
    fun onLanguageSelected(language: String) = update { this.language.set(language) }

    /** Пересоздавать ли окно после смены языка: решает координатор по уровню API. */
    val languageChangeRestarts: Boolean
        get() = language.restartRequired

    /** Динамические цвета Android 12+ вместо фирменной палитры. */
    fun onDynamicColorChanged(enabled: Boolean) = update { setDynamicColorUseCase(enabled) }

    /** Показывать фотографии контактов. */
    fun onShowPhotosChanged(enabled: Boolean) = update { setShowPhotosUseCase(enabled) }

    /** Не показывать номера и адреса в виджете избранного. */
    fun onWidgetHideNumbersChanged(enabled: Boolean) = update { setWidgetHideNumbersUseCase(enabled) }

    /** Защита приложения PIN-кодом. */
    fun onAppLockChanged(
        enabled: Boolean,
        pin: String,
    ) = update { setAppLockUseCase(enabled, pin) }

    /** Текущий PIN перед сменой: хэш считается медленно, уводим с главного потока. */
    suspend fun verifyAppLockPin(
        pin: String,
        hash: String,
    ): Boolean = withContext(Dispatchers.Default) { pinHasher.verify(pin, hash) }

    /** Разблокировка по биометрии: действует, только если биометрия есть на устройстве. */
    fun onAppLockBiometricsChanged(enabled: Boolean) = update { setAppLockBiometricsUseCase(enabled) }

    /** Скрывать содержимое окна в недавних задачах. */
    fun onSecureWindowChanged(enabled: Boolean) = update { setSecureWindowUseCase(enabled) }

    /** Напоминания о днях рождения: включение, срок предупреждения и время суток. */
    fun onRemindersChanged(
        enabled: Boolean,
        leadDays: Int,
        time: ReminderTime,
    ) = update {
        if (!reminders.apply(enabled, leadDays, time)) {
            errorFlow.value = AppError.SCHEDULE_FAILED
        }
    }

    /** Вернуть настройки к значениям по умолчанию. */
    fun onResetSettings() = update { reset.reset() }

    // Catch-all осознанный: ошибка записи настроек не должна ронять экран.
    private fun update(block: suspend () -> Unit) {
        viewModelScope.launch {
            safeCall(SETTINGS_TAG, "update settings failed") {
                block()
            }
        }
    }
}
