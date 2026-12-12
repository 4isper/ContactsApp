package com.m4isper.contactsapp.presentation.contacts.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.AccountSyncInfo
import com.m4isper.contactsapp.domain.model.contact.AccountSyncStatus
import com.m4isper.contactsapp.domain.model.contact.ContactAccount
import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.contact.normalizeContactTextForMatch
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.domain.model.group.styleKey
import com.m4isper.contactsapp.presentation.common.account.contactAccountLabel
import com.m4isper.contactsapp.presentation.common.account.contactAccountTitle
import com.m4isper.contactsapp.presentation.common.groups.GroupNameSheet
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.components.AppMenu
import com.m4isper.contactsapp.ui.components.AppMenuDivider
import com.m4isper.contactsapp.ui.components.AppMenuItem
import com.m4isper.contactsapp.ui.components.GroupStyleMarker
import com.m4isper.contactsapp.ui.components.SearchField
import com.m4isper.contactsapp.ui.components.menuAnchorSemantics
import com.m4isper.contactsapp.ui.components.rememberAppMenuState
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import com.m4isper.contactsapp.ui.theme.PillShape
import com.m4isper.contactsapp.ui.theme.toColor
import com.m4isper.contactsapp.ui.theme.toImageVector

/** До семи групп меню быстрее листа: один тап и без модального затемнения. */
internal const val GROUPS_MENU_LIMIT = 7

@Composable
internal fun FilterHeader(
    showFavoritesOnly: Boolean,
    onFavoritesOnlyChange: () -> Unit,
    modifier: Modifier = Modifier,
    groups: List<ContactGroup> = emptyList(),
    groupStyles: Map<String, GroupStyle> = emptyMap(),
    selectedGroupId: Long? = null,
    onGroupSelected: (Long?) -> Unit = {},
    accounts: List<ContactAccount> = emptyList(),
    selectedAccount: ContactAccount? = null,
    onAccountSelected: (ContactAccount?) -> Unit = {},
    onCreateGroup: (String) -> Unit = {},
    onManageGroupsClick: () -> Unit = {},
    accountSyncInfos: List<AccountSyncInfo> = emptyList(),
    onRetrySync: () -> Unit = {},
) {
    val spacing = LocalSpacing.current
    var showNewGroupDialog by remember { mutableStateOf(false) }
    val selectedGroup = groups.firstOrNull { it.id == selectedGroupId }
    Column(modifier = modifier.fillMaxWidth()) {
        // Поле поиска переехало в HomeTopBar (issue 62); здесь остались только фильтры.
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = spacing.m),
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            FilterChip(
                selected = showFavoritesOnly,
                onClick = onFavoritesOnlyChange,
                shape = PillShape,
                label = { Text(stringResource(R.string.filter_favorites)) },
                leadingIcon =
                    if (showFavoritesOnly) {
                        {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = null,
                            )
                        }
                    } else {
                        null
                    },
                modifier =
                    Modifier
                        .padding(vertical = spacing.xs)
                        .testTag("favorites_chip"),
            )
            GroupsFilterChip(
                groups = groups,
                groupStyles = groupStyles,
                selectedGroup = selectedGroup,
                onGroupSelected = onGroupSelected,
                onCreateGroupClick = { showNewGroupDialog = true },
                onManageGroupsClick = onManageGroupsClick,
                modifier =
                    Modifier
                        .padding(vertical = spacing.xs)
                        .testTag("groups_chip"),
            )
            if (accounts.isNotEmpty()) {
                AccountFilterChip(
                    accounts = accounts,
                    selectedAccount = selectedAccount,
                    onAccountSelected = onAccountSelected,
                    accountSyncInfos = accountSyncInfos,
                    onRetrySync = onRetrySync,
                    modifier =
                        Modifier
                            .padding(vertical = spacing.xs)
                            .testTag("account_chip"),
                )
            }
        }
    }

    if (showNewGroupDialog) {
        GroupNameSheet(
            title = stringResource(R.string.groups_new),
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { name ->
                showNewGroupDialog = false
                onCreateGroup(name)
            },
            onDismiss = { showNewGroupDialog = false },
            confirmTestTag = "filter_create_group_confirm",
        )
    }
}

/** Чип фильтра по группе: показывает активную группу и открывает меню выбора. */
@Composable
private fun GroupsFilterChip(
    groups: List<ContactGroup>,
    groupStyles: Map<String, GroupStyle>,
    selectedGroup: ContactGroup?,
    onGroupSelected: (Long?) -> Unit,
    onCreateGroupClick: () -> Unit,
    onManageGroupsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val menu = rememberAppMenuState()
    // Подпись аккаунта под каждым пунктом нужна только когда группы пришли из разных аккаунтов:
    // при одном аккаунте она повторяет «Local» и удваивает высоту списка.
    val showAccountLabel = remember(groups) { groups.map { it.account }.distinct().size > 1 }
    Box(modifier = modifier) {
        FilterChip(
            selected = selectedGroup != null,
            onClick = menu::open,
            shape = PillShape,
            modifier =
                Modifier
                    .widthIn(max = 220.dp)
                    .menuAnchorSemantics(menu.expanded),
            label = {
                Text(
                    text = selectedGroup?.title ?: stringResource(R.string.filter_groups),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon =
                selectedGroup?.let { group ->
                    val style = groupStyles[group.styleKey()]
                    if (style != null) {
                        { GroupStyleMarker(style = style) }
                    } else {
                        { Icon(Icons.AutoMirrored.Filled.Label, contentDescription = null) }
                    }
                },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                )
            },
        )
        if (groups.size > GROUPS_MENU_LIMIT) {
            if (menu.expanded) {
                GroupsSheet(
                    groups = groups,
                    groupStyles = groupStyles,
                    selectedGroup = selectedGroup,
                    onGroupSelected = onGroupSelected,
                    onCreateGroupClick = onCreateGroupClick,
                    onManageGroupsClick = onManageGroupsClick,
                    onDismiss = menu::close,
                )
            }
        } else {
            AppMenu(
                expanded = menu.expanded,
                onDismissRequest = menu::close,
            ) {
                AppMenuItem(
                    text = stringResource(R.string.groups_all),
                    onClick = {
                        menu.close()
                        onGroupSelected(null)
                    },
                    selected = selectedGroup == null,
                    selectable = true,
                    modifier = Modifier.testTag("group_all_item"),
                )
                groups.forEach { group ->
                    val style = groupStyles[group.styleKey()]
                    AppMenuItem(
                        text = group.title,
                        subtitle = if (showAccountLabel) contactAccountLabel(group.account) else null,
                        onClick = {
                            menu.close()
                            onGroupSelected(group.id)
                        },
                        icon = style?.icon?.toImageVector(),
                        iconTint = style?.color?.toColor(),
                        dotColor = style?.takeIf { it.icon == null }?.color?.toColor(),
                        selected = group.id == selectedGroup?.id,
                        selectable = true,
                        modifier = Modifier.testTag("group_item_${group.id}"),
                    )
                }
                AppMenuDivider()
                AppMenuItem(
                    text = stringResource(R.string.groups_new),
                    onClick = {
                        menu.close()
                        onCreateGroupClick()
                    },
                    icon = Icons.Filled.Add,
                    modifier = Modifier.testTag("group_new_item"),
                )
                AppMenuItem(
                    text = stringResource(R.string.groups_manage),
                    onClick = {
                        menu.close()
                        onManageGroupsClick()
                    },
                    icon = Icons.Filled.Edit,
                    modifier = Modifier.testTag("group_manage_item"),
                )
            }
        }
    }
}

/**
 * Лист выбора группы: поиск по названию и полный список вместо меню.
 * Включается, когда групп больше [GROUPS_MENU_LIMIT] — меню на таком количестве
 * превращается в простыню без поиска и перекрывает список контактов.
 */
@Composable
internal fun GroupsSheet(
    groups: List<ContactGroup>,
    groupStyles: Map<String, GroupStyle> = emptyMap(),
    selectedGroup: ContactGroup?,
    onGroupSelected: (Long?) -> Unit,
    onCreateGroupClick: () -> Unit,
    onManageGroupsClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalSpacing.current
    var query by remember { mutableStateOf("") }
    val visibleGroups = remember(groups, query) { filterGroups(groups, query) }
    val showAccountLabel = remember(groups) { groups.map { it.account }.distinct().size > 1 }
    AppBottomSheet(onDismissRequest = onDismiss) {
        // На планшете лист занимает всю ширину экрана: содержимое держим в читаемой колонке.
        Column(
            modifier =
                Modifier
                    .widthIn(max = spacing.contentMaxWidth)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
        ) {
            SearchField(
                value = query,
                onValueChange = { query = it },
                testTag = "groups_search_field",
            )
            Column(
                modifier =
                    Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(top = spacing.s),
            ) {
                GroupSheetRow(
                    title = stringResource(R.string.groups_all),
                    subtitle = null,
                    selected = selectedGroup == null,
                    onClick = {
                        onDismiss()
                        onGroupSelected(null)
                    },
                    testTag = "sheet_group_all",
                )
                visibleGroups.forEach { group ->
                    GroupSheetRow(
                        title = group.title,
                        style = groupStyles[group.styleKey()],
                        subtitle = if (showAccountLabel) contactAccountLabel(group.account) else null,
                        selected = group.id == selectedGroup?.id,
                        onClick = {
                            onDismiss()
                            onGroupSelected(group.id)
                        },
                        testTag = "sheet_group_${group.id}",
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = spacing.s))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onCreateGroupClick()
                    },
                    modifier = Modifier.testTag("sheet_group_new"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.groups_new),
                        modifier = Modifier.padding(start = spacing.s),
                    )
                }
                TextButton(
                    onClick = {
                        onDismiss()
                        onManageGroupsClick()
                    },
                    modifier = Modifier.testTag("sheet_group_manage"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.groups_manage),
                        modifier = Modifier.padding(start = spacing.s),
                    )
                }
            }
        }
    }
}

/** Отбор групп по подстроке: та же нормализация, что у поиска контактов. */
internal fun filterGroups(
    groups: List<ContactGroup>,
    query: String,
): List<ContactGroup> {
    val normalizedQuery = normalizeContactTextForMatch(query)
    if (normalizedQuery.isEmpty()) return groups
    return groups.filter { normalizeContactTextForMatch(it.title).contains(normalizedQuery) }
}

@Composable
private fun GroupSheetRow(
    title: String,
    subtitle: String?,
    style: GroupStyle? = null,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val spacing = LocalSpacing.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(testTag)
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = onClick,
                ).heightIn(min = spacing.xxl + spacing.xl)
                .padding(vertical = spacing.xs),
    ) {
        if (style != null) {
            GroupStyleMarker(
                style = style,
                modifier = Modifier.padding(end = spacing.s),
            )
        } else {
            // Слот маркера занят всегда: названия групп выровнены независимо от оформления.
            Spacer(modifier = Modifier.size(spacing.s + 24.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Чип фильтра по аккаунту: все аккаунты, локальный или конкретный синхронизируемый. */
@Composable
private fun AccountFilterChip(
    accounts: List<ContactAccount>,
    selectedAccount: ContactAccount?,
    onAccountSelected: (ContactAccount?) -> Unit,
    modifier: Modifier = Modifier,
    accountSyncInfos: List<AccountSyncInfo> = emptyList(),
    onRetrySync: () -> Unit = {},
) {
    val menu = rememberAppMenuState()
    val nowMs = rememberSyncNow(accountSyncInfos)
    val selectedSyncInfo = selectedAccount.syncInfo(accountSyncInfos)
    Box(modifier = modifier) {
        FilterChip(
            selected = selectedAccount != null,
            onClick = menu::open,
            shape = PillShape,
            label = {
                Text(
                    text =
                        selectedAccount?.let { contactAccountTitle(it) }
                            ?: stringResource(R.string.filter_accounts),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon =
                if (selectedAccount != null) {
                    {
                        if (selectedSyncInfo?.syncStatus == AccountSyncStatus.ERROR) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = stringResource(R.string.account_sync_error),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        } else {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = null,
                            )
                        }
                    }
                } else {
                    null
                },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                )
            },
            modifier =
                Modifier
                    .widthIn(max = 220.dp)
                    .menuAnchorSemantics(menu.expanded),
        )
        AppMenu(
            expanded = menu.expanded,
            onDismissRequest = menu::close,
        ) {
            AppMenuItem(
                text = stringResource(R.string.filter_accounts_all),
                onClick = {
                    menu.close()
                    onAccountSelected(null)
                },
                selected = selectedAccount == null,
                selectable = true,
                modifier = Modifier.testTag("account_all_item"),
            )
            accounts.forEach { account ->
                val syncInfo = account.syncInfo(accountSyncInfos)
                val status = syncInfo?.let { syncStatusText(it, nowMs) }
                AppMenuItem(
                    text = contactAccountTitle(account),
                    subtitle = accountDetailText(account, status),
                    onClick = {
                        menu.close()
                        onAccountSelected(account)
                    },
                    selected = selectedAccount == account,
                    selectable = true,
                    modifier = Modifier.testTag("account_item_${account.testKey()}"),
                )
                if (syncInfo?.syncStatus == AccountSyncStatus.ERROR) {
                    AppMenuItem(
                        text = stringResource(R.string.account_sync_retry),
                        onClick = {
                            menu.close()
                            onRetrySync()
                        },
                        icon = Icons.Filled.Refresh,
                        modifier = Modifier.testTag("account_sync_retry_${account.testKey()}"),
                    )
                }
            }
        }
    }
}

private fun ContactAccount?.syncInfo(infos: List<AccountSyncInfo>): AccountSyncInfo? =
    this
        ?.takeUnless { it.isLocal }
        ?.let { account -> infos.firstOrNull { it.account == account } }

private fun ContactAccount.testKey(): String =
    if (isLocal) {
        "local"
    } else {
        "${type.orEmpty()}_${name.orEmpty()}"
    }
