package com.m4isper.contactsapp.presentation.contacts.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.contacts.displayName
import com.m4isper.contactsapp.domain.contacts.textMatchRanges
import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.domain.model.settings.ListDensity
import com.m4isper.contactsapp.domain.model.settings.SwipeAction
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.presentation.common.share.copyToClipboard
import com.m4isper.contactsapp.presentation.common.share.openEmail
import com.m4isper.contactsapp.ui.components.AppMenu
import com.m4isper.contactsapp.ui.components.AppMenuDivider
import com.m4isper.contactsapp.ui.components.AppMenuItem
import com.m4isper.contactsapp.ui.components.HapticImpact
import com.m4isper.contactsapp.ui.components.ListAvatar
import com.m4isper.contactsapp.ui.components.LocalNameOrder
import com.m4isper.contactsapp.ui.components.LocalSwipeActions
import com.m4isper.contactsapp.ui.components.availableWith
import com.m4isper.contactsapp.ui.components.labelRes
import com.m4isper.contactsapp.ui.components.performHapticFeedback
import com.m4isper.contactsapp.ui.theme.BrandIcon
import com.m4isper.contactsapp.ui.theme.BrandIcons
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/** Строка списка: карточка на `surfaceContainerLow` с зазором до соседних строк. */
@Composable
internal fun ContactCard(
    contact: ContactDetails,
    isFavorite: Boolean,
    selected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    density: ListDensity = ListDensity.COMFORTABLE,
    onCall: (() -> Unit)? = null,
    onSms: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    showFavoriteQuickAction: Boolean,
    highlightQuery: String = "",
) {
    val spacing = LocalSpacing.current
    RowContent(
        contact = contact,
        isFavorite = isFavorite,
        selected = selected,
        isSelectionMode = isSelectionMode,
        onClick = onClick,
        onLongClick = onLongClick,
        density = density,
        onCall = onCall,
        onSms = onSms,
        onToggleFavorite = onToggleFavorite,
        showFavoriteQuickAction = showFavoriteQuickAction,
        highlightQuery = highlightQuery,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.m, vertical = spacing.xs),
    )
}

@Composable
private fun RowContent(
    contact: ContactDetails,
    isFavorite: Boolean,
    selected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    density: ListDensity,
    onCall: (() -> Unit)?,
    onSms: (() -> Unit)?,
    onToggleFavorite: (() -> Unit)?,
    showFavoriteQuickAction: Boolean,
    highlightQuery: String,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val swipe = LocalSwipeActions.current
    val call = onCall?.takeIf { contact.phones.isNotEmpty() }
    val sms = onSms?.takeIf { contact.phones.isNotEmpty() }
    val email = contact.primaryEmail?.address
    // Направление живёт, только если выбранное действие есть чем выполнить:
    // иначе пользователь просил звонок, а получил бы письмо или ничего.
    val startAction =
        swipe.start.availableWith(
            canCall = call != null,
            canSms = sms != null,
            canEmail = email != null,
        )
    val endAction =
        swipe.end.availableWith(
            canCall = call != null,
            canSms = sms != null,
            canEmail = email != null,
        )

    if (isSelectionMode || (startAction == SwipeAction.NONE && endAction == SwipeAction.NONE)) {
        ContactCardSurface(
            contact = contact,
            isFavorite = isFavorite,
            selected = selected,
            isSelectionMode = isSelectionMode,
            onClick = onClick,
            onLongClick = onLongClick,
            density = density,
            onCall = call,
            onSms = sms,
            onToggleFavorite = onToggleFavorite,
            showFavoriteQuickAction = showFavoriteQuickAction,
            highlightQuery = highlightQuery,
            modifier = modifier,
        )
        return
    }

    SwipeableContactCard(
        startAction = startAction,
        endAction = endAction,
        onSwipe = { action -> performSwipeAction(action, ctx, call, sms, email) },
        modifier = modifier,
    ) {
        ContactCardSurface(
            contact = contact,
            isFavorite = isFavorite,
            selected = selected,
            isSelectionMode = isSelectionMode,
            onClick = onClick,
            onLongClick = onLongClick,
            density = density,
            onCall = call,
            onSms = sms,
            onToggleFavorite = onToggleFavorite,
            showFavoriteQuickAction = showFavoriteQuickAction,
            highlightQuery = highlightQuery,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Обёртка строки в свайп: направление включается только для действия с данными,
 * а подсветка показывает то, что сработает, ещё до отпускания пальца.
 */
@Composable
private fun SwipeableContactCard(
    startAction: SwipeAction,
    endAction: SwipeAction,
    onSwipe: (SwipeAction) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val swipeState = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()
    SwipeToDismissBox(
        state = swipeState,
        modifier = modifier,
        enableDismissFromStartToEnd = startAction != SwipeAction.NONE,
        enableDismissFromEndToStart = endAction != SwipeAction.NONE,
        onDismiss = { direction: SwipeToDismissBoxValue ->
            when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> onSwipe(startAction)
                SwipeToDismissBoxValue.EndToStart -> onSwipe(endAction)
                SwipeToDismissBoxValue.Settled -> Unit
            }
            scope.launch { swipeState.reset() }
        },
        backgroundContent = {
            SwipeActionBackground(
                action =
                    when (swipeState.dismissDirection) {
                        SwipeToDismissBoxValue.StartToEnd -> startAction
                        SwipeToDismissBoxValue.EndToStart -> endAction
                        SwipeToDismissBoxValue.Settled -> SwipeAction.NONE
                    },
                alignEnd = swipeState.dismissDirection == SwipeToDismissBoxValue.EndToStart,
                modifier = Modifier.fillMaxSize(),
            )
        },
        content = content,
    )
}

/** Выполняет выбранное действие; звонок идёт через тот же обработчик, что и из меню строки. */
private fun performSwipeAction(
    action: SwipeAction,
    ctx: Context,
    call: (() -> Unit)?,
    sms: (() -> Unit)?,
    email: String?,
) {
    when (action) {
        SwipeAction.CALL -> {
            performHapticFeedback(ctx, HapticImpact.Medium)
            call?.invoke()
        }
        SwipeAction.SMS -> {
            performHapticFeedback(ctx, HapticImpact.Light)
            sms?.invoke()
        }
        SwipeAction.EMAIL -> {
            performHapticFeedback(ctx, HapticImpact.Light)
            email?.let { openEmail(ctx, it) }
        }
        SwipeAction.NONE -> Unit
    }
}

@Suppress("LongMethod") // Осознанно: карточка рисует аватар, имя, метки и действия в одной composable-функции.
@Composable
private fun ContactCardSurface(
    contact: ContactDetails,
    isFavorite: Boolean,
    selected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    density: ListDensity,
    onCall: (() -> Unit)?,
    onSms: (() -> Unit)?,
    onToggleFavorite: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showFavoriteQuickAction: Boolean,
    highlightQuery: String,
) {
    val spacing = LocalSpacing.current
    val ctx = LocalContext.current
    val nameOrder = LocalNameOrder.current
    val compact = density == ListDensity.COMPACT
    // Меню показываем, когда есть хоть одно действие: телефон (звонок/СМС/копия)
    // или почта (письмо/копия) — email-only контакты тоже получают быстрые действия.
    val hasQuickActions = onCall != null || onSms != null || contact.primaryEmail != null

    // Каждая строка — карточка: в светлой теме surfaceContainerLow даёт заметный,
    // но мягкий контур; выделение добавляет тональную заливку и рамку.
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    val subtitleColor =
        if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border =
            if (selected) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                null
            },
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .testTag("contact_row_${contact.contactId}")
                .then(
                    if (isSelectionMode) {
                        Modifier.selectable(
                            selected = selected,
                            role = Role.Checkbox,
                            onClick = onClick,
                        )
                    } else {
                        Modifier.combinedClickable(
                            onClick = onClick,
                            onLongClick = onLongClick,
                        )
                    },
                ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier.padding(
                    horizontal = spacing.m,
                    vertical = if (compact) spacing.xs else spacing.m,
                ),
        ) {
            ListAvatar(
                name = contact.displayName(nameOrder),
                photoUri = contact.photo?.uri,
                size = if (compact) spacing.avatarList - spacing.s else spacing.avatarList,
                selected = selected && isSelectionMode,
            )

            Spacer(modifier = Modifier.width(spacing.m))

            Column(modifier = Modifier.weight(1f)) {
                val displayName = contact.displayName(nameOrder)
                val subtitle = contactSubtitle(contact)
                val highlightColor = MaterialTheme.colorScheme.primary
                Text(
                    text =
                        highlighted(
                            text = displayName,
                            ranges = textMatchRanges(displayName, highlightQuery),
                            color = highlightColor,
                        ),
                    style = MaterialTheme.typography.titleMedium,
                    // При крупном шрифте имени даём две строки: обрывок из 5–7 символов нечитаем.
                    maxLines = if (LocalDensity.current.fontScale >= 1.5f) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    // Телефон ищем по цифрам, почту — по тексту: подсветка должна
                    // попадать в то, чем контакт реально совпал.
                    text =
                        highlighted(
                            text = subtitle,
                            ranges = subtitleMatchRanges(contact, subtitle, highlightQuery),
                            color = highlightColor,
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isSelectionMode) {
                // Выбор считывается через аватар (фон primary + галочку) и рамку карточки;
                // отдельный Checkbox убран, чтобы не дублировать признак.
            } else {
                FavoriteAndOverflowActions(
                    contact = contact,
                    isFavorite = isFavorite,
                    showFavoriteQuickAction = showFavoriteQuickAction,
                    hasQuickActions = hasQuickActions,
                    onCall = onCall,
                    onSms = onSms,
                    onToggleFavorite = onToggleFavorite,
                )
            }
        }
    }
}

/** Хвостовые действия строки: favorite (если влезает) и overflow-меню. */
@Composable
private fun FavoriteAndOverflowActions(
    contact: ContactDetails,
    isFavorite: Boolean,
    showFavoriteQuickAction: Boolean,
    hasQuickActions: Boolean,
    onCall: (() -> Unit)?,
    onSms: (() -> Unit)?,
    onToggleFavorite: (() -> Unit)?,
) {
    val spacing = LocalSpacing.current
    var menuOpen by remember { mutableStateOf(false) }
    if (showFavoriteQuickAction) {
        FavoriteQuickAction(
            contactId = contact.contactId,
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
        )
    }
    if (hasQuickActions) {
        Box {
            IconButton(
                onClick = { menuOpen = true },
                modifier =
                    Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("quick_actions_${contact.contactId}"),
            ) {
                BrandIcon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.action_more),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(spacing.xl),
                )
            }
            QuickActionsMenu(
                contactId = contact.contactId,
                contact = contact,
                expanded = menuOpen,
                onDismiss = { menuOpen = false },
                onCall = onCall,
                onSms = onSms,
                showFavorite = showFavoriteQuickAction,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite,
            )
        }
    }
}

@Composable
private fun FavoriteQuickAction(
    contactId: Long,
    isFavorite: Boolean,
    onToggleFavorite: (() -> Unit)?,
) {
    val spacing = LocalSpacing.current
    if (onToggleFavorite == null) {
        if (isFavorite) {
            BrandIcon(
                imageVector = BrandIcons.Favorite,
                contentDescription = null,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(spacing.xl),
            )
        }
        return
    }
    IconButton(
        onClick = onToggleFavorite,
        modifier =
            Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("quick_favorite_$contactId"),
    ) {
        BrandIcon(
            imageVector =
                if (isFavorite) BrandIcons.Favorite else BrandIcons.FavoriteBorder,
            contentDescription =
                stringResource(
                    if (isFavorite) R.string.action_remove_favorite else R.string.action_add_favorite,
                ),
            // Активное избранное — tertiary, как в шапке деталей; кнопка активна
            // в обоих состояниях, disabled-тинт здесь ошибочен.
            color =
                if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(spacing.xl),
        )
    }
}

/**
 * Быстрые действия строки. Поведение одинаково для меню и свайпа и описано здесь:
 * звонок всегда подтверждается диалогом, СМС запускается сразу.
 * Иконка есть у каждого пункта: пункт без неё начинал текст на 36 dp левее остальных.
 */
@Composable
private fun QuickActionsMenu(
    contactId: Long,
    contact: ContactDetails,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onCall: (() -> Unit)?,
    onSms: (() -> Unit)?,
    showFavorite: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: (() -> Unit)?,
) {
    val ctx = LocalContext.current
    AppMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        if (onCall != null) {
            AppMenuItem(
                text = stringResource(R.string.action_call),
                onClick = {
                    onDismiss()
                    onCall()
                },
                icon = BrandIcons.Call,
                modifier = Modifier.testTag("quick_call_$contactId"),
            )
        }
        if (onSms != null) {
            AppMenuItem(
                text = stringResource(R.string.action_send_sms),
                onClick = {
                    onDismiss()
                    onSms()
                },
                icon = BrandIcons.Message,
                modifier = Modifier.testTag("quick_sms_$contactId"),
            )
        }
        contact.primaryEmail?.let { email ->
            AppMenuItem(
                text = stringResource(R.string.action_send_email),
                onClick = {
                    onDismiss()
                    openEmail(ctx, email.address)
                },
                icon = Icons.Filled.Email,
                modifier = Modifier.testTag("quick_email_$contactId"),
            )
        }
        if (!showFavorite && onToggleFavorite != null) {
            AppMenuItem(
                text =
                    stringResource(
                        if (isFavorite) R.string.action_remove_favorite else R.string.action_add_favorite,
                    ),
                onClick = {
                    onDismiss()
                    onToggleFavorite()
                },
                icon = if (isFavorite) BrandIcons.Favorite else BrandIcons.FavoriteBorder,
                modifier = Modifier.testTag("quick_favorite_menu_$contactId"),
            )
        }
        // Копирование — отдельная группа: разделитель отделяет его от «связаться».
        if (contact.primaryEmail != null || contact.primaryPhone != null) {
            AppMenuDivider()
        }
        contact.primaryEmail?.let { email ->
            AppMenuItem(
                text = stringResource(R.string.action_copy_email),
                onClick = {
                    onDismiss()
                    copyToClipboard(ctx, email.address)
                },
                icon = Icons.Filled.ContentCopy,
                modifier = Modifier.testTag("quick_copy_email_$contactId"),
            )
        }
        contact.primaryPhone?.let { phone ->
            AppMenuItem(
                text = stringResource(R.string.action_copy_phone),
                onClick = {
                    onDismiss()
                    copyToClipboard(ctx, phone.number)
                },
                icon = Icons.Filled.ContentCopy,
                modifier = Modifier.testTag("quick_copy_phone_$contactId"),
            )
        }
    }
}

@Composable
private fun SwipeActionBackground(
    action: SwipeAction,
    alignEnd: Boolean,
    modifier: Modifier = Modifier,
) {
    if (action == SwipeAction.NONE) return
    val spacing = LocalSpacing.current
    val (icon, color) =
        when (action) {
            SwipeAction.CALL -> BrandIcons.Call to MaterialTheme.colorScheme.primary
            SwipeAction.SMS -> BrandIcons.Message to MaterialTheme.colorScheme.tertiary
            SwipeAction.EMAIL -> Icons.Filled.Email to MaterialTheme.colorScheme.secondary
            SwipeAction.NONE -> return
        }
    Row(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .background(color.copy(alpha = 0.16f))
                .padding(horizontal = spacing.xl),
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandIcon(
            imageVector = icon,
            contentDescription = stringResource(action.labelRes()),
            color = color,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
internal fun contactSubtitle(contact: ContactDetails): String =
    if (contact.phones.isEmpty()) {
        contact.primaryEmail
            ?.address
            .orEmpty()
    } else {
        val primary =
            contact.primaryPhone
                ?.number
                .orEmpty()
                .ltrIsolated()
        if (contact.phones.size <= 1) {
            primary
        } else {
            "$primary · " +
                pluralStringResource(
                    R.plurals.phone_count_extra,
                    contact.phones.size - 1,
                    contact.phones.size - 1,
                )
        }
    }

/**
 * Постоянная ширина хрома строки: поля строки, аватар, промежуток до текста,
 * favourite, overflow и колонка быстрой прокрутки (48 dp).
 */
internal const val ROW_FIXED_WIDTH_DP = 228

/** Минимальная читаемая ширина колонки имени. */
internal const val MIN_NAME_WIDTH_DP = 136

/**
 * Виден ли favorite как быстрое действие: колонка имени должна остаться
 * читаемой с учётом масштаба шрифта, иначе избранное уходит в overflow.
 * [availableWidthDp] — ширина, которая реально досталась списку: на планшете
 * это панель list-detail, а не всё окно.
 */
internal fun favoriteQuickActionVisible(
    availableWidthDp: Int,
    fontScale: Float,
): Boolean = availableWidthDp - ROW_FIXED_WIDTH_DP >= MIN_NAME_WIDTH_DP * fontScale
