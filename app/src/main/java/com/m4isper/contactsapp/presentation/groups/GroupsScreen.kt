package com.m4isper.contactsapp.presentation.groups

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.presentation.common.Loadable
import com.m4isper.contactsapp.presentation.common.account.contactAccountLabel
import com.m4isper.contactsapp.presentation.common.groups.GroupNameSheet
import com.m4isper.contactsapp.presentation.common.message
import com.m4isper.contactsapp.presentation.common.permissions.rememberWritePermissionGate
import com.m4isper.contactsapp.ui.components.AppMenu
import com.m4isper.contactsapp.ui.components.AppMenuDivider
import com.m4isper.contactsapp.ui.components.AppMenuItem
import com.m4isper.contactsapp.ui.components.ConfirmDialog
import com.m4isper.contactsapp.ui.components.EmptyState
import com.m4isper.contactsapp.ui.components.ErrorState
import com.m4isper.contactsapp.ui.components.GroupStyleBadge
import com.m4isper.contactsapp.ui.components.LoadingState
import com.m4isper.contactsapp.ui.components.menuAnchorSemantics
import com.m4isper.contactsapp.ui.components.rememberAppMenuState
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** Насколько приглушается группа, скрытая из фильтров. */
private const val HIDDEN_ALPHA = 0.55f

/** Тень под перетаскиваемой строкой: она визуально отрывается от списка. */
private val DRAG_ELEVATION = 8.dp

/** Управление группами (метками): создание, переименование, оформление и удаление. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    onGroupClick: (Long) -> Unit = {},
    viewModel: GroupsViewModel = metroViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<ContactGroup?>(null) }
    var deleteTarget by remember { mutableStateOf<ContactGroup?>(null) }
    var styleTarget by remember { mutableStateOf<GroupItem?>(null) }

    val writeGate =
        rememberWritePermissionGate(
            onDenied = {
                Toast.makeText(context, R.string.permission_write_rationale, Toast.LENGTH_SHORT).show()
            },
        )
    LaunchedEffect(Unit) {
        viewModel.load()
    }

    val errorText = uiState.error?.message()
    LaunchedEffect(uiState.error) {
        errorText?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.onErrorHandled()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.groups_title)) },
                navigationIcon = {
                    // На широком окне раздел уже выбран в рейле: стрелка дублирует навигацию.
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("groups_back_button"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("add_group_fab"),
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = stringResource(R.string.groups_new),
                )
            }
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
                    icon = Icons.AutoMirrored.Filled.Label,
                    title = stringResource(R.string.groups_empty),
                    description = stringResource(R.string.groups_empty_desc),
                    primaryLabel = stringResource(R.string.groups_create_action),
                    onPrimaryClick = { showCreateDialog = true },
                    modifier = screenModifier,
                )
            is Loadable.Error ->
                ErrorState(
                    error = content.error,
                    onRetry = viewModel::load,
                    modifier = screenModifier,
                )
            is Loadable.Content ->
                GroupList(
                    items = content.data,
                    onOpen = onGroupClick,
                    onRename = { renameTarget = it },
                    onDelete = { deleteTarget = it },
                    onStyle = { styleTarget = it },
                    onReorder = viewModel::onReorder,
                    onMove = viewModel::onMove,
                    onToggleHidden = viewModel::onToggleHidden,
                    onTogglePinned = viewModel::onTogglePinned,
                    modifier = screenModifier,
                )
        }
    }

    if (showCreateDialog) {
        GroupNameSheet(
            title = stringResource(R.string.groups_new),
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { title ->
                showCreateDialog = false
                viewModel.onCreate(title)
            },
            onDismiss = { showCreateDialog = false },
            confirmTestTag = "create_group_confirm",
        )
    }

    renameTarget?.let { group ->
        GroupNameSheet(
            title = stringResource(R.string.group_rename),
            confirmLabel = stringResource(R.string.editor_save),
            initialName = group.title,
            onConfirm = { title ->
                renameTarget = null
                viewModel.onRename(group, title)
            },
            onDismiss = { renameTarget = null },
            confirmTestTag = "rename_group_confirm",
        )
    }

    GroupStyleHost(
        target = styleTarget,
        content = uiState.content,
        onConfirm = { group, style -> viewModel.onStyleChange(group, style) },
        onDismiss = { styleTarget = null },
    )

    deleteTarget?.let { group ->
        ConfirmDialog(
            title = stringResource(R.string.group_delete_title),
            text = stringResource(R.string.group_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deleteTarget = null
                viewModel.onDelete(group.id)
            },
            onDismiss = { deleteTarget = null },
            danger = true,
            confirmTestTag = "confirm_group_delete",
        )
    }
}

@Composable
private fun GroupList(
    items: List<GroupItem>,
    onOpen: (Long) -> Unit,
    onRename: (ContactGroup) -> Unit,
    onDelete: (ContactGroup) -> Unit,
    onStyle: (GroupItem) -> Unit,
    onReorder: (List<ContactGroup>) -> Unit,
    onMove: (ContactGroup, Int) -> Unit,
    onToggleHidden: (ContactGroup, Boolean) -> Unit,
    onTogglePinned: (ContactGroup, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val listState = rememberLazyListState()
    // Порядок во время перетаскивания живёт локально: провайдер узнаёт о нём только на отпускании.
    var localItems by remember(items) { mutableStateOf(items) }
    var draggedId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = spacing.fabClearance),
        modifier = modifier.testTag("groups_list"),
    ) {
        items(
            items = localItems,
            key = { it.group.id },
        ) { item ->
            val index = localItems.indexOfFirst { it.group.id == item.group.id }
            val isDragging = draggedId == item.group.id
            GroupRow(
                item = item,
                isDragging = isDragging,
                dragOffsetY = if (isDragging) dragOffset else 0f,
                canMoveUp = index > 0,
                canMoveDown = index in 0 until localItems.lastIndex,
                onMoveUp = { onMove(item.group, -1) },
                onMoveDown = { onMove(item.group, 1) },
                onOpen = { onOpen(item.group.id) },
                onRename = { onRename(item.group) },
                onDelete = { onDelete(item.group) },
                onStyle = { onStyle(item) },
                onToggleHidden = { onToggleHidden(item.group, !item.hidden) },
                onTogglePinned = { onTogglePinned(item.group, !item.pinned) },
                dragModifier =
                    Modifier.pointerInput(item.group.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                draggedId = item.group.id
                                dragOffset = 0f
                            },
                            onDrag = drag@{ change, dragAmount ->
                                change.consume()
                                dragOffset += dragAmount.y
                                val info =
                                    listState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { it.key == item.group.id } ?: return@drag
                                val middle = info.offset + dragOffset + info.size / 2f
                                val target =
                                    listState.layoutInfo.visibleItemsInfo.firstOrNull {
                                        it.key != item.group.id &&
                                            middle >= it.offset &&
                                            middle <= it.offset + it.size
                                    } ?: return@drag
                                val from = localItems.indexOfFirst { it.group.id == item.group.id }
                                val to = localItems.indexOfFirst { it.group.id == (target.key as Long) }
                                if (from < 0 || to < 0) return@drag
                                localItems = localItems.toMutableList().apply { add(to, removeAt(from)) }
                                // Компенсируем скачок: после обмена строка остаётся под пальцем.
                                dragOffset += (info.offset - target.offset).toFloat()
                            },
                            onDragEnd = {
                                draggedId = null
                                dragOffset = 0f
                                if (localItems != items) onReorder(localItems.map { it.group })
                            },
                            onDragCancel = {
                                draggedId = null
                                dragOffset = 0f
                                localItems = items
                            },
                        )
                    },
                modifier =
                    Modifier
                        .animateItem()
                        .padding(horizontal = spacing.m, vertical = spacing.xs),
            )
        }
    }
}

/** Ручка порядка: перетаскивание живёт на всей карточке, а для TalkBack — те же шаги действиями. */
@Composable
private fun GroupDragHandle(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    testTag: String,
) {
    val label = stringResource(R.string.groups_reorder)
    val moveUpLabel = stringResource(R.string.action_move_up)
    val moveDownLabel = stringResource(R.string.action_move_down)
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(40.dp)
                .testTag(testTag)
                .semantics {
                    contentDescription = label
                    customActions =
                        buildList {
                            if (canMoveUp) {
                                add(
                                    CustomAccessibilityAction(moveUpLabel) {
                                        onMoveUp()
                                        true
                                    },
                                )
                            }
                            if (canMoveDown) {
                                add(
                                    CustomAccessibilityAction(moveDownLabel) {
                                        onMoveDown()
                                        true
                                    },
                                )
                            }
                        }
                },
    ) {
        Icon(
            imageVector = Icons.Filled.DragIndicator,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun GroupRow(
    item: GroupItem,
    isDragging: Boolean,
    dragOffsetY: Float,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onStyle: () -> Unit,
    onToggleHidden: () -> Unit,
    onTogglePinned: () -> Unit,
    dragModifier: Modifier,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val menu = rememberAppMenuState()
    Card(
        onClick = onOpen,
        elevation =
            CardDefaults.cardElevation(
                defaultElevation = if (isDragging) DRAG_ELEVATION else 0.dp,
            ),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        modifier =
            modifier
                .fillMaxWidth()
                .zIndex(if (isDragging) 1f else 0f)
                .graphicsLayer { translationY = dragOffsetY }
                .then(dragModifier)
                .testTag("group_row_${item.group.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier.padding(
                    start = spacing.m,
                    top = spacing.s,
                    bottom = spacing.s,
                ),
        ) {
            val styleDescription = stringResource(R.string.settings_appearance)
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onStyle)
                        .semantics { contentDescription = styleDescription }
                        .testTag("group_style_${item.group.id}"),
            ) {
                GroupStyleBadge(
                    style = item.style,
                    withEditAffordance = true,
                )
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(start = spacing.m)
                        // Скрытая из фильтров группа остаётся в списке, но приглушена.
                        .alpha(if (item.hidden) HIDDEN_ALPHA else 1f),
            ) {
                Text(
                    text = item.group.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        pluralStringResource(
                            R.plurals.group_members_count,
                            item.contactCount,
                            item.contactCount,
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = contactAccountLabel(item.group.account),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("group_account_${item.group.id}"),
                )
            }
            GroupDragHandle(
                canMoveUp = canMoveUp,
                canMoveDown = canMoveDown,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                testTag = "reorder_group_${item.group.id}",
            )
            Box {
                IconButton(
                    onClick = menu::open,
                    modifier =
                        Modifier
                            .menuAnchorSemantics(menu.expanded)
                            .testTag("group_actions_${item.group.id}"),
                ) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.action_more),
                    )
                }
                AppMenu(
                    expanded = menu.expanded,
                    onDismissRequest = menu::close,
                ) {
                    AppMenuItem(
                        text = stringResource(R.string.group_rename),
                        onClick = {
                            menu.close()
                            onRename()
                        },
                        icon = Icons.Filled.Edit,
                        modifier = Modifier.testTag("rename_group_${item.group.id}"),
                    )
                    AppMenuItem(
                        text =
                            stringResource(
                                if (item.pinned) R.string.groups_unpin else R.string.groups_pin,
                            ),
                        onClick = {
                            menu.close()
                            onTogglePinned()
                        },
                        icon = Icons.Filled.PushPin,
                        selected = item.pinned,
                        modifier = Modifier.testTag("pin_group_${item.group.id}"),
                    )
                    AppMenuItem(
                        text = stringResource(R.string.action_move_up),
                        onClick = {
                            menu.close()
                            onMoveUp()
                        },
                        icon = Icons.Filled.KeyboardArrowUp,
                        enabled = canMoveUp,
                        modifier = Modifier.testTag("move_up_group_${item.group.id}"),
                    )
                    AppMenuItem(
                        text = stringResource(R.string.action_move_down),
                        onClick = {
                            menu.close()
                            onMoveDown()
                        },
                        icon = Icons.Filled.KeyboardArrowDown,
                        enabled = canMoveDown,
                        modifier = Modifier.testTag("move_down_group_${item.group.id}"),
                    )
                    AppMenuItem(
                        text = stringResource(R.string.groups_show_in_filters),
                        onClick = {
                            menu.close()
                            onToggleHidden()
                        },
                        icon =
                            if (item.hidden) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                        selected = !item.hidden,
                        modifier = Modifier.testTag("visibility_group_${item.group.id}"),
                    )
                    AppMenuDivider()
                    AppMenuItem(
                        text = stringResource(R.string.action_delete),
                        onClick = {
                            menu.close()
                            onDelete()
                        },
                        icon = Icons.Filled.Delete,
                        destructive = true,
                        modifier = Modifier.testTag("delete_group_${item.group.id}"),
                    )
                }
            }
        }
    }
}

/**
 * Показывает лист оформления для выбранной строки. Внутри живёт черновик: изменения
 * применяются по «Done», поэтому лист можно закрыть без последствий.
 */
@Composable
private fun GroupStyleHost(
    target: GroupItem?,
    content: Loadable<List<GroupItem>>,
    onConfirm: (ContactGroup, GroupStyle?) -> Unit,
    onDismiss: () -> Unit,
) {
    if (target == null) return
    val item = (content as? Loadable.Content)?.data?.firstOrNull { it.group.id == target.group.id } ?: return
    var draft by remember(item.group.id) { mutableStateOf(item.style ?: GroupStyle()) }
    GroupStyleSheet(
        groupTitle = item.group.title,
        draft = draft,
        onDraftChange = { draft = it },
        onConfirm = {
            onConfirm(item.group, draft.takeIf { it != GroupStyle() })
            onDismiss()
        },
        onDismiss = onDismiss,
    )
}
