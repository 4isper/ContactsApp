package com.m4isper.contactsapp.presentation.details

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.contacts.displayName
import com.m4isper.contactsapp.domain.model.contact.ContactAccount
import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.domain.model.contact.PhoneNumber
import com.m4isper.contactsapp.domain.model.settings.NameOrder
import com.m4isper.contactsapp.presentation.common.Loadable
import com.m4isper.contactsapp.presentation.common.account.contactAccountTitle
import com.m4isper.contactsapp.presentation.common.call.ConfirmCallDialog
import com.m4isper.contactsapp.presentation.common.call.rememberCallHandler
import com.m4isper.contactsapp.presentation.common.format.phoneText
import com.m4isper.contactsapp.presentation.common.permissions.openAppSettings
import com.m4isper.contactsapp.presentation.common.permissions.rememberWritePermissionGate
import com.m4isper.contactsapp.presentation.common.permissions.showWriteDeniedSnackbar
import com.m4isper.contactsapp.presentation.common.share.contactAsText
import com.m4isper.contactsapp.presentation.common.share.copyToClipboard
import com.m4isper.contactsapp.presentation.common.share.openEmail
import com.m4isper.contactsapp.presentation.common.share.openSms
import com.m4isper.contactsapp.presentation.common.share.shareContact
import com.m4isper.contactsapp.presentation.common.share.shareContactAsQr
import com.m4isper.contactsapp.presentation.common.share.shareContactAsText
import com.m4isper.contactsapp.presentation.editor.components.AccountPickerDialog
import com.m4isper.contactsapp.presentation.widget.ContactsWidgetProvider
import com.m4isper.contactsapp.ui.components.ConfirmDialog
import com.m4isper.contactsapp.ui.components.EmptyState
import com.m4isper.contactsapp.ui.components.ErrorState
import com.m4isper.contactsapp.ui.components.LoadingState
import com.m4isper.contactsapp.ui.components.LocalNameOrder
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private data class CallTarget(
    val name: String,
    val phone: PhoneNumber,
)

/** Что пользователь хочет сделать с аккаунтом контакта. */
private enum class AccountAction {
    COPY,
    MOVE,
}

@Composable
fun ContactDetailsScreen(
    contactId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContactDetailsViewModel = metroViewModel(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestCall = rememberCallHandler()
    val scope = rememberCoroutineScope()
    // Право на запись запрашиваем в момент переключения избранного, а не при открытии карточки.
    val writeGate =
        rememberWritePermissionGate(
            onDenied = {
                scope.launch { showWriteDeniedSnackbar(context, snackbarHostState) }
            },
        )

    var pendingConfirm by remember { mutableStateOf<CallTarget?>(null) }
    var showAccountPicker by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<AccountAction?>(null) }
    var pendingMoveAccount by remember { mutableStateOf<ContactAccount?>(null) }
    var qrPreviewVCard by remember { mutableStateOf<String?>(null) }
    var photoViewerUri by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val details = (uiState.content as? Loadable.Content)?.data
    val nameOrder = LocalNameOrder.current
    var heroNameBottom by remember { mutableStateOf<Float?>(null) }
    val heroNameVisible = rememberHeroNameVisible(listState, heroNameBottom)

    LaunchedEffect(contactId) {
        viewModel.load(contactId)
    }

    LifecycleResumeEffect(contactId) {
        viewModel.refresh()
        onPauseOrDispose { /* no-op */ }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DetailsTopBar(
                title = details?.displayName(nameOrder),
                showTitle = details != null && !heroNameVisible,
                shareable = details,
                onBack = onBack,
                onEdit = onEdit,
                onShare = {
                    scope.launch {
                        shareOrFail(context, viewModel.vCardText()) { shareContact(context, it) }
                    }
                },
                onShareAsText = {
                    scope.launch {
                        shareDetailsAsText(context, details, nameOrder)
                    }
                },
                onShowQr = {
                    scope.launch {
                        shareOrFail(context, viewModel.vCardText()) { qrPreviewVCard = it }
                    }
                },
                onCopyToAccount = {
                    pendingAction = AccountAction.COPY
                    showAccountPicker = true
                },
                onMoveToAccount = {
                    pendingAction = AccountAction.MOVE
                    showAccountPicker = true
                },
            )
        },
    ) { innerPadding ->
        val screenModifier =
            Modifier
                .fillMaxSize()
                .padding(innerPadding)

        when (val content = uiState.content) {
            is Loadable.Loading -> LoadingState(screenModifier)
            is Loadable.Empty ->
                EmptyState(
                    icon = Icons.Filled.PersonSearch,
                    title = stringResource(R.string.contact_not_found),
                    modifier = screenModifier,
                )
            is Loadable.Error ->
                ErrorState(
                    error = content.error,
                    onRetry = viewModel::refresh,
                    modifier = screenModifier,
                )
            is Loadable.Content ->
                DetailsContent(
                    details = content.data,
                    isFavorite = uiState.isFavorite,
                    listState = listState,
                    onCallClick = { phone ->
                        pendingConfirm = CallTarget(content.data.displayName(nameOrder), phone)
                    },
                    onSmsClick = { openSms(context, it.number) },
                    onEmailClick = { openEmail(context, it) },
                    onCopyClick = { copyToClipboard(context, it) },
                    onPhotoClick = { photoViewerUri = it },
                    onToggleFavorite = {
                        writeGate.run { launchFavoriteToggle(scope, viewModel, context) }
                    },
                    onHeroNameBottom = { heroNameBottom = it },
                    modifier = screenModifier,
                    groups = uiState.groups,
                )
        }
    }

    pendingConfirm?.let { target ->
        ConfirmCallDialog(
            contactName = target.name,
            phoneText = phoneText(target.phone),
            onConfirm = {
                pendingConfirm = null
                requestCall(target.phone.number)
            },
            onDismiss = { pendingConfirm = null },
        )
    }

    // Смена аккаунта: выбор аккаунта и подтверждение переноса с удалением исходника.
    DetailsEventToast(uiState.event, snackbarHostState, viewModel::onEventHandled)

    AccountChangeDialogs(
        uiState = uiState,
        showAccountPicker = showAccountPicker,
        pendingMoveAccount = pendingMoveAccount,
        onAccountPicked = { account ->
            showAccountPicker = false
            when (pendingAction) {
                AccountAction.COPY -> {
                    pendingAction = null
                    viewModel.onCopyToAccount(account)
                }
                AccountAction.MOVE -> pendingMoveAccount = account
                null -> Unit
            }
        },
        onPickerDismissed = { showAccountPicker = false },
        onMoveConfirmed = { account ->
            pendingMoveAccount = null
            viewModel.onMoveToAccount(account)
        },
        onMoveDismissed = { pendingMoveAccount = null },
    )

    qrPreviewVCard?.let { vCard ->
        QrPreviewSheet(
            contactName = details?.displayName(nameOrder).orEmpty(),
            vCardText = vCard,
            onShare = { scope.launch { shareContactAsQr(context, vCard) } },
            onDismiss = { qrPreviewVCard = null },
        )
    }

    ContactPhotoViewer(
        details = details,
        nameOrder = nameOrder,
        photoUri = photoViewerUri,
        onDismiss = { photoViewerUri = null },
    )
}

/** Просмотр фото: диалог существует, только пока выбрано фото. */
@Composable
private fun ContactPhotoViewer(
    details: ContactDetails?,
    nameOrder: NameOrder,
    photoUri: String?,
    onDismiss: () -> Unit,
) {
    val uri = photoUri ?: return
    ContactPhotoDialog(
        name = details?.displayName(nameOrder).orEmpty(),
        photoUri = uri,
        onDismiss = onDismiss,
    )
}

/**
 * Имя шапки на экране, пока его низ ниже верха списка. Сравниваем с реальным низом имени,
 * а не с низом шапки: у короткого контакта шапка не уезжает целиком, и от неё остаётся полоса.
 */
@Composable
private fun rememberHeroNameVisible(
    listState: LazyListState,
    nameBottom: Float?,
): Boolean {
    val visible by
        remember(listState, nameBottom) {
            derivedStateOf {
                val info = listState.layoutInfo
                if (info.totalItemsCount == 0) return@derivedStateOf true
                val bottom = nameBottom ?: return@derivedStateOf true
                // Нет шапки среди видимых — она уехала целиком, имя уже не на экране.
                val hero = info.visibleItemsInfo.firstOrNull { it.index == 0 } ?: return@derivedStateOf false
                hero.offset + bottom > info.viewportStartOffset
            }
        }
    return visible
}

/** Переключает избранное и обновляет виджет только после успешной записи. */
private fun launchFavoriteToggle(
    scope: CoroutineScope,
    viewModel: ContactDetailsViewModel,
    context: Context,
) {
    scope.launch {
        if (viewModel.toggleFavorite()) {
            ContactsWidgetProvider.refresh(context)
        }
    }
}

/**
 * Одноразовые события карточки: большинство показываем тостом,
 * сбой записи избранного — снекбаром с переходом в настройки.
 */
@Composable
private fun DetailsEventToast(
    event: DetailsEvent?,
    snackbarHostState: SnackbarHostState,
    onHandled: () -> Unit,
) {
    val context = LocalContext.current

    // Строки читаем в композиции — они конфигурационно-зависимые
    // и будут обновлены при смене Configuration.
    val copyDone = stringResource(R.string.details_copy_done)
    val moveDone = stringResource(R.string.details_move_done)
    val accountFailed = stringResource(R.string.details_account_failed)
    val favoriteFailed = stringResource(R.string.details_favorite_failed)
    val openSettings = stringResource(R.string.permission_open_settings)

    LaunchedEffect(event) {
        when (event) {
            is DetailsEvent.ContactCopied ->
                Toast.makeText(context, copyDone, Toast.LENGTH_SHORT).show()

            is DetailsEvent.ContactMoved ->
                Toast.makeText(context, moveDone, Toast.LENGTH_SHORT).show()

            DetailsEvent.AccountActionFailed ->
                Toast.makeText(context, accountFailed, Toast.LENGTH_SHORT).show()

            DetailsEvent.FavoriteWriteFailed -> {
                val result =
                    snackbarHostState.showSnackbar(
                        message = favoriteFailed,
                        actionLabel = openSettings,
                    )
                if (result == SnackbarResult.ActionPerformed) {
                    openAppSettings(context)
                }
            }

            null -> return@LaunchedEffect
        }
        onHandled()
    }
}

/** Диалоги смены аккаунта: выбор аккаунта и подтверждение переноса. */
@Composable
private fun AccountChangeDialogs(
    uiState: DetailsUiState,
    showAccountPicker: Boolean,
    pendingMoveAccount: ContactAccount?,
    onAccountPicked: (ContactAccount) -> Unit,
    onPickerDismissed: () -> Unit,
    onMoveConfirmed: (ContactAccount) -> Unit,
    onMoveDismissed: () -> Unit,
) {
    if (showAccountPicker) {
        AccountPickerDialog(
            accounts = uiState.accounts,
            selected = null,
            onSelect = onAccountPicked,
            onDismiss = onPickerDismissed,
        )
    }
    pendingMoveAccount?.let { account ->
        ConfirmDialog(
            title = stringResource(R.string.details_move_confirm_title),
            text = stringResource(R.string.details_move_confirm_text, contactAccountTitle(account)),
            confirmLabel = stringResource(R.string.details_move_to_account),
            onConfirm = { onMoveConfirmed(account) },
            onDismiss = onMoveDismissed,
        )
    }
}

/** Делится контактом текстом: без деталей показываем ошибку, а не падаем. */
private suspend fun shareDetailsAsText(
    context: Context,
    details: ContactDetails?,
    nameOrder: NameOrder,
) {
    shareOrFail(context, details?.let { contactAsText(it, nameOrder) }) { shareContactAsText(context, it) }
}

/** Общий гейт для share-путей: пустое содержимое — тост об ошибке, иначе действие. */
private suspend fun shareOrFail(
    context: Context,
    content: String?,
    action: suspend (String) -> Unit,
) {
    if (content.isNullOrBlank()) {
        Toast.makeText(context, R.string.share_failed, Toast.LENGTH_SHORT).show()
    } else {
        action(content)
    }
}
