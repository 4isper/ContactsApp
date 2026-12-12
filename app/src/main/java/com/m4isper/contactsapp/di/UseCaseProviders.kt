package com.m4isper.contactsapp.di

import com.m4isper.contactsapp.domain.repository.ContactSummariesReader
import com.m4isper.contactsapp.domain.repository.ContactsAccounts
import com.m4isper.contactsapp.domain.repository.ContactsMerger
import com.m4isper.contactsapp.domain.repository.ContactsReader
import com.m4isper.contactsapp.domain.repository.ContactsWriter
import com.m4isper.contactsapp.domain.repository.FavoritesRepository
import com.m4isper.contactsapp.domain.repository.GroupLayoutRepository
import com.m4isper.contactsapp.domain.repository.GroupStyleRepository
import com.m4isper.contactsapp.domain.repository.GroupsRepository
import com.m4isper.contactsapp.domain.repository.settings.AccountSettings
import com.m4isper.contactsapp.domain.repository.settings.AppearanceSettings
import com.m4isper.contactsapp.domain.repository.settings.LanguageSettings
import com.m4isper.contactsapp.domain.repository.settings.ListSettings
import com.m4isper.contactsapp.domain.repository.settings.PrivacySettings
import com.m4isper.contactsapp.domain.repository.settings.ReminderSettings
import com.m4isper.contactsapp.domain.repository.settings.SettingsMaintenance
import com.m4isper.contactsapp.domain.repository.settings.SettingsReader
import com.m4isper.contactsapp.domain.security.PinHasher
import com.m4isper.contactsapp.domain.usecase.contacts.CopyContactToAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.CreateContactUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.DeleteContactsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.ExportContactsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetAccountSyncInfosUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactAccountsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactDetailsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactFormUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactSummariesUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactsPageUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetContactsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetDefaultContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetLastContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.GetProfileContactIdUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.ImportContactsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.LoadContactPhotoUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.MergeContactsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.MoveContactToAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.ObserveFavoritesUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.RefreshFavoritesUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.RemoveFavoriteUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.SetContactPhotoUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.SetDefaultContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.SetLastContactAccountUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.ToggleFavoriteUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.UnmergeContactsUseCase
import com.m4isper.contactsapp.domain.usecase.contacts.UpdateContactUseCase
import com.m4isper.contactsapp.domain.usecase.groups.AddContactsToGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.CreateGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.DeleteGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.GetContactGroupsUseCase
import com.m4isper.contactsapp.domain.usecase.groups.GetGroupMembershipUseCase
import com.m4isper.contactsapp.domain.usecase.groups.GetGroupsUseCase
import com.m4isper.contactsapp.domain.usecase.groups.MergeGroupsUseCase
import com.m4isper.contactsapp.domain.usecase.groups.ObserveGroupLayoutUseCase
import com.m4isper.contactsapp.domain.usecase.groups.ObserveGroupStylesUseCase
import com.m4isper.contactsapp.domain.usecase.groups.RemoveContactsFromGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.RenameGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupHiddenUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupOrderUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupPinnedUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupStyleUseCase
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
import com.m4isper.contactsapp.domain.vcard.VCardCodec
import dev.zacsweers.metro.Provides

// Подавление осознанное: это список сборки, а не логика - по одному методу на use case.
// Сборка use cases: их создаёт composition root, а не фреймворк внедрения
// зависимостей в самом домене. Конструкторы use cases не знают про DI.
@Suppress("TooManyFunctions")
interface UseCaseProviders {
    @Provides
    fun provideAddContactsToGroupUseCase(groupsRepository: GroupsRepository): AddContactsToGroupUseCase =
        AddContactsToGroupUseCase(
            groupsRepository,
        )

    @Provides
    fun provideCopyContactToAccountUseCase(
        contactsReader: ContactsReader,
        contactsWriter: ContactsWriter,
    ): CopyContactToAccountUseCase =
        CopyContactToAccountUseCase(
            contactsReader,
            contactsWriter,
        )

    @Provides
    fun provideCreateContactUseCase(contactsWriter: ContactsWriter): CreateContactUseCase =
        CreateContactUseCase(
            contactsWriter,
        )

    @Provides
    fun provideCreateGroupUseCase(groupsRepository: GroupsRepository): CreateGroupUseCase =
        CreateGroupUseCase(
            groupsRepository,
        )

    @Provides
    fun provideDeleteContactsUseCase(
        contactsWriter: ContactsWriter,
        favoritesRepository: FavoritesRepository,
    ): DeleteContactsUseCase =
        DeleteContactsUseCase(
            contactsWriter,
            favoritesRepository,
        )

    @Provides
    fun provideDeleteGroupUseCase(groupsRepository: GroupsRepository): DeleteGroupUseCase =
        DeleteGroupUseCase(
            groupsRepository,
        )

    @Provides
    fun provideExportContactsUseCase(
        getContactDetailsUseCase: GetContactDetailsUseCase,
        loadContactPhotoUseCase: LoadContactPhotoUseCase,
        getGroupsUseCase: GetGroupsUseCase,
        getGroupMembershipUseCase: GetGroupMembershipUseCase,
        vCardCodec: VCardCodec,
    ): ExportContactsUseCase =
        ExportContactsUseCase(
            getContactDetailsUseCase,
            loadContactPhotoUseCase,
            getGroupsUseCase,
            getGroupMembershipUseCase,
            vCardCodec,
        )

    @Provides
    fun provideGetAccountSyncInfosUseCase(contactsAccounts: ContactsAccounts): GetAccountSyncInfosUseCase =
        GetAccountSyncInfosUseCase(
            contactsAccounts,
        )

    @Provides
    fun provideGetContactAccountUseCase(contactsAccounts: ContactsAccounts): GetContactAccountUseCase =
        GetContactAccountUseCase(
            contactsAccounts,
        )

    @Provides
    fun provideGetContactAccountsUseCase(contactsAccounts: ContactsAccounts): GetContactAccountsUseCase =
        GetContactAccountsUseCase(
            contactsAccounts,
        )

    @Provides
    fun provideGetContactSummariesUseCase(reader: ContactSummariesReader): GetContactSummariesUseCase =
        GetContactSummariesUseCase(
            reader,
        )

    @Provides
    fun provideGetContactDetailsUseCase(contactsReader: ContactsReader): GetContactDetailsUseCase =
        GetContactDetailsUseCase(
            contactsReader,
        )

    @Provides
    fun provideGetContactFormUseCase(contactsReader: ContactsReader): GetContactFormUseCase =
        GetContactFormUseCase(
            contactsReader,
        )

    @Provides
    fun provideGetContactGroupsUseCase(groupsRepository: GroupsRepository): GetContactGroupsUseCase =
        GetContactGroupsUseCase(
            groupsRepository,
        )

    @Provides
    fun provideGetContactsPageUseCase(contactsReader: ContactsReader): GetContactsPageUseCase =
        GetContactsPageUseCase(
            contactsReader,
        )

    @Provides
    fun provideGetContactsUseCase(contactsReader: ContactsReader): GetContactsUseCase =
        GetContactsUseCase(
            contactsReader,
        )

    @Provides
    fun provideGetDefaultContactAccountUseCase(settingsReader: SettingsReader): GetDefaultContactAccountUseCase =
        GetDefaultContactAccountUseCase(
            settingsReader,
        )

    @Provides
    fun provideGetGroupMembershipUseCase(groupsRepository: GroupsRepository): GetGroupMembershipUseCase =
        GetGroupMembershipUseCase(
            groupsRepository,
        )

    @Provides
    fun provideGetGroupsUseCase(groupsRepository: GroupsRepository): GetGroupsUseCase =
        GetGroupsUseCase(
            groupsRepository,
        )

    @Provides
    fun provideGetLastContactAccountUseCase(settingsReader: SettingsReader): GetLastContactAccountUseCase =
        GetLastContactAccountUseCase(
            settingsReader,
        )

    @Provides
    fun provideGetProfileContactIdUseCase(contactsReader: ContactsReader): GetProfileContactIdUseCase =
        GetProfileContactIdUseCase(
            contactsReader,
        )

    @Provides
    fun provideImportContactsUseCase(
        createContactUseCase: CreateContactUseCase,
        mergeContactsUseCase: MergeContactsUseCase,
        setContactPhotoUseCase: SetContactPhotoUseCase,
        addContactsToGroupUseCase: AddContactsToGroupUseCase,
        getGroupsUseCase: GetGroupsUseCase,
        deleteContactsUseCase: DeleteContactsUseCase,
    ): ImportContactsUseCase =
        ImportContactsUseCase(
            createContactUseCase,
            mergeContactsUseCase,
            setContactPhotoUseCase,
            addContactsToGroupUseCase,
            getGroupsUseCase,
            deleteContactsUseCase,
        )

    @Provides
    fun provideLoadContactPhotoUseCase(contactsReader: ContactsReader): LoadContactPhotoUseCase =
        LoadContactPhotoUseCase(
            contactsReader,
        )

    @Provides
    fun provideMergeContactsUseCase(contactsMerger: ContactsMerger): MergeContactsUseCase =
        MergeContactsUseCase(
            contactsMerger,
        )

    @Provides
    fun provideMergeGroupsUseCase(groupsRepository: GroupsRepository): MergeGroupsUseCase =
        MergeGroupsUseCase(
            groupsRepository,
        )

    @Provides
    fun provideMoveContactToAccountUseCase(
        copyContactToAccountUseCase: CopyContactToAccountUseCase,
        contactsWriter: ContactsWriter,
    ): MoveContactToAccountUseCase =
        MoveContactToAccountUseCase(
            copyContactToAccountUseCase,
            contactsWriter,
        )

    @Provides
    fun provideObserveFavoritesUseCase(favoritesRepository: FavoritesRepository): ObserveFavoritesUseCase =
        ObserveFavoritesUseCase(
            favoritesRepository,
        )

    @Provides
    fun provideObserveGroupLayoutUseCase(groupLayoutRepository: GroupLayoutRepository): ObserveGroupLayoutUseCase =
        ObserveGroupLayoutUseCase(
            groupLayoutRepository,
        )

    @Provides
    fun provideObserveGroupStylesUseCase(groupStyleRepository: GroupStyleRepository): ObserveGroupStylesUseCase =
        ObserveGroupStylesUseCase(
            groupStyleRepository,
        )

    @Provides
    fun provideObserveSettingsUseCase(settingsReader: SettingsReader): ObserveSettingsUseCase =
        ObserveSettingsUseCase(
            settingsReader,
        )

    @Provides
    fun provideRefreshFavoritesUseCase(favoritesRepository: FavoritesRepository): RefreshFavoritesUseCase =
        RefreshFavoritesUseCase(
            favoritesRepository,
        )

    @Provides
    fun provideRemoveContactsFromGroupUseCase(groupsRepository: GroupsRepository): RemoveContactsFromGroupUseCase =
        RemoveContactsFromGroupUseCase(
            groupsRepository,
        )

    @Provides
    fun provideRemoveFavoriteUseCase(favoritesRepository: FavoritesRepository): RemoveFavoriteUseCase =
        RemoveFavoriteUseCase(
            favoritesRepository,
        )

    @Provides
    fun provideRenameGroupUseCase(groupsRepository: GroupsRepository): RenameGroupUseCase =
        RenameGroupUseCase(
            groupsRepository,
        )

    @Provides
    fun provideResetSettingsUseCase(settingsMaintenance: SettingsMaintenance): ResetSettingsUseCase =
        ResetSettingsUseCase(
            settingsMaintenance,
        )

    @Provides
    fun provideSetAppLanguageUseCase(languageSettings: LanguageSettings): SetAppLanguageUseCase =
        SetAppLanguageUseCase(
            languageSettings,
        )

    @Provides
    fun provideSetAppLockUseCase(
        privacySettings: PrivacySettings,
        pinHasher: PinHasher,
    ): SetAppLockUseCase =
        SetAppLockUseCase(
            privacySettings,
            pinHasher,
        )

    @Provides
    fun provideSetAppLockBiometricsUseCase(privacySettings: PrivacySettings): SetAppLockBiometricsUseCase =
        SetAppLockBiometricsUseCase(
            privacySettings,
        )

    @Provides
    fun provideSetContactPhotoUseCase(contactsWriter: ContactsWriter): SetContactPhotoUseCase =
        SetContactPhotoUseCase(
            contactsWriter,
        )

    @Provides
    fun provideSetDefaultContactAccountUseCase(accountSettings: AccountSettings): SetDefaultContactAccountUseCase =
        SetDefaultContactAccountUseCase(
            accountSettings,
        )

    @Provides
    fun provideSetDynamicColorUseCase(appearanceSettings: AppearanceSettings): SetDynamicColorUseCase =
        SetDynamicColorUseCase(
            appearanceSettings,
        )

    @Provides
    fun provideSetFavoritesFirstUseCase(listSettings: ListSettings): SetFavoritesFirstUseCase =
        SetFavoritesFirstUseCase(
            listSettings,
        )

    @Provides
    fun provideSetGroupHiddenUseCase(groupLayoutRepository: GroupLayoutRepository): SetGroupHiddenUseCase =
        SetGroupHiddenUseCase(
            groupLayoutRepository,
        )

    @Provides
    fun provideSetGroupPinnedUseCase(groupLayoutRepository: GroupLayoutRepository): SetGroupPinnedUseCase =
        SetGroupPinnedUseCase(
            groupLayoutRepository,
        )

    @Provides
    fun provideSetGroupOrderUseCase(groupLayoutRepository: GroupLayoutRepository): SetGroupOrderUseCase =
        SetGroupOrderUseCase(
            groupLayoutRepository,
        )

    @Provides
    fun provideSetGroupStyleUseCase(groupStyleRepository: GroupStyleRepository): SetGroupStyleUseCase =
        SetGroupStyleUseCase(
            groupStyleRepository,
        )

    @Provides
    fun provideSetLastContactAccountUseCase(accountSettings: AccountSettings): SetLastContactAccountUseCase =
        SetLastContactAccountUseCase(
            accountSettings,
        )

    @Provides
    fun provideSetListDensityUseCase(listSettings: ListSettings): SetListDensityUseCase =
        SetListDensityUseCase(
            listSettings,
        )

    @Provides
    fun provideSetRemindersUseCase(reminderSettings: ReminderSettings): SetRemindersUseCase =
        SetRemindersUseCase(
            reminderSettings,
        )

    @Provides
    fun provideSetSecureWindowUseCase(privacySettings: PrivacySettings): SetSecureWindowUseCase =
        SetSecureWindowUseCase(
            privacySettings,
        )

    @Provides
    fun provideSetShowPhotosUseCase(appearanceSettings: AppearanceSettings): SetShowPhotosUseCase =
        SetShowPhotosUseCase(
            appearanceSettings,
        )

    @Provides
    fun provideSetWidgetHideNumbersUseCase(appearanceSettings: AppearanceSettings): SetWidgetHideNumbersUseCase =
        SetWidgetHideNumbersUseCase(
            appearanceSettings,
        )

    @Provides
    fun provideSetSortOrderUseCase(listSettings: ListSettings): SetSortOrderUseCase =
        SetSortOrderUseCase(
            listSettings,
        )

    @Provides
    fun provideSetNameOrderUseCase(listSettings: ListSettings): SetNameOrderUseCase =
        SetNameOrderUseCase(
            listSettings,
        )

    @Provides
    fun provideSetSwipeStartActionUseCase(listSettings: ListSettings): SetSwipeStartActionUseCase =
        SetSwipeStartActionUseCase(
            listSettings,
        )

    @Provides
    fun provideSetSwipeEndActionUseCase(listSettings: ListSettings): SetSwipeEndActionUseCase =
        SetSwipeEndActionUseCase(
            listSettings,
        )

    @Provides
    fun provideSetThemeModeUseCase(appearanceSettings: AppearanceSettings): SetThemeModeUseCase =
        SetThemeModeUseCase(
            appearanceSettings,
        )

    @Provides
    fun provideToggleFavoriteUseCase(favoritesRepository: FavoritesRepository): ToggleFavoriteUseCase =
        ToggleFavoriteUseCase(
            favoritesRepository,
        )

    @Provides
    fun provideUnmergeContactsUseCase(contactsMerger: ContactsMerger): UnmergeContactsUseCase =
        UnmergeContactsUseCase(
            contactsMerger,
        )

    @Provides
    fun provideUpdateContactUseCase(contactsWriter: ContactsWriter): UpdateContactUseCase =
        UpdateContactUseCase(
            contactsWriter,
        )
}
