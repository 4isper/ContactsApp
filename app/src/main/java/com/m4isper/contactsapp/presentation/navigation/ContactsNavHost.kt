package com.m4isper.contactsapp.presentation.navigation

import android.content.Context
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Merge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.window.core.layout.WindowSizeClass
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.StartRequest
import com.m4isper.contactsapp.presentation.contacts.ContactsNavigationAction
import com.m4isper.contactsapp.presentation.contacts.ContactsScreen
import com.m4isper.contactsapp.presentation.details.ContactDetailsScreen
import com.m4isper.contactsapp.presentation.duplicates.DuplicateReviewScreen
import com.m4isper.contactsapp.presentation.duplicates.DuplicatesScreen
import com.m4isper.contactsapp.presentation.duplicates.DuplicatesViewModel
import com.m4isper.contactsapp.presentation.editor.ContactEditorScreen
import com.m4isper.contactsapp.presentation.editor.EditorResult
import com.m4isper.contactsapp.presentation.groups.GroupDetailScreen
import com.m4isper.contactsapp.presentation.groups.GroupsScreen
import com.m4isper.contactsapp.presentation.import.ImportPreviewScreen
import com.m4isper.contactsapp.presentation.import.ImportPreviewViewModel
import com.m4isper.contactsapp.presentation.intent.StartAction
import com.m4isper.contactsapp.presentation.recents.RecentsScreen
import com.m4isper.contactsapp.presentation.settings.LanguageScreen
import com.m4isper.contactsapp.presentation.settings.LicensesScreen
import com.m4isper.contactsapp.presentation.settings.SettingsScreen
import com.m4isper.contactsapp.presentation.settings.SwipeActionsScreen
import com.m4isper.contactsapp.presentation.widget.WidgetsSettingsScreen
import com.m4isper.contactsapp.ui.components.EmptyState
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object ContactsListKey : NavKey

@Serializable
data object GroupsKey : NavKey

@Serializable
data object DuplicatesKey : NavKey

@Serializable
data class DuplicateReviewKey(
    val targetId: Long,
    val sourceIds: List<Long>,
) : NavKey

@Serializable
data object RecentsKey : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
data object LanguageKey : NavKey

@Serializable
data object SwipeActionsKey : NavKey

@Serializable
data object WidgetsSettingsKey : NavKey

@Serializable
data object LicensesKey : NavKey

@Serializable
data object ImportPreviewKey : NavKey

@Serializable
data class GroupDetailKey(
    val groupId: Long,
) : NavKey

@Serializable
data class ContactDetailsKey(
    val contactId: Long,
) : NavKey

@Serializable
data class ContactEditorKey(
    val contactId: Long? = null,
    /** Номер сеанса правки: новый сеанс — новая форма, даже для того же контакта. */
    val sessionId: Long = 0L,
) : NavKey

// Сцена list-detail на каждую пару «список ↔ деталь»: иначе записи разных разделов
// попадают в одну сцену, и плейсхолдер детали берётся у чужого списка.
private const val SCENE_CONTACTS = "contacts"
private const val SCENE_GROUPS = "groups"
private const val SCENE_DUPLICATES = "duplicates"

/**
 * Открыть детали: на узком экране — push поверх списка,
 * на широком (рядом уже открыты детали) — замена текущей записи,
 * чтобы стек не рос.
 */
internal fun navigateToDetails(
    backStack: MutableList<NavKey>,
    contactId: Long,
) {
    val key = ContactDetailsKey(contactId)
    if (backStack.lastOrNull() is ContactDetailsKey) {
        backStack[backStack.lastIndex] = key
    } else {
        backStack.add(key)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ContactsNavHost(
    modifier: Modifier = Modifier,
    startRequest: StartRequest? = null,
    onRestartRequired: () -> Unit = {},
) {
    val context = LocalContext.current
    val backStack = rememberNavBackStack(ContactsListKey)
    val importViewModel: ImportPreviewViewModel = metroViewModel()
    // Список и панель предпросмотра дубликатов — один экран на двоих.
    val duplicatesViewModel: DuplicatesViewModel = metroViewModel()
    var pickMode by remember { mutableStateOf(false) }
    var showFavorites by remember { mutableStateOf(false) }
    var editorSession by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    // Итог правки приходит из редактора через ResultEventBus: показываем snackbar
    // на том экране, откуда редактор открыли.
    val listSnackbarHostState = remember { SnackbarHostState() }
    val detailsSnackbarHostState = remember { SnackbarHostState() }
    val editorSavedMessage = stringResource(R.string.editor_saved_snackbar)
    val editorDeletedMessage = stringResource(R.string.editor_deleted_snackbar)
    val editorResultMessage: (EditorResult) -> String = { result ->
        if (result == EditorResult.Saved) editorSavedMessage else editorDeletedMessage
    }

    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive =
        remember(windowAdaptiveInfo) {
            calculatePaneScaffoldDirective(windowAdaptiveInfo)
                .copy(horizontalPartitionSpacerSize = 0.dp)
        }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    // Запуск из системы: открыть контакт, создать, выбрать или принять .vcf.
    LaunchedEffect(startRequest?.id) {
        when (val action = startRequest?.action) {
            null,
            StartAction.List,
            -> Unit
            is StartAction.OpenContact -> backStack.add(ContactDetailsKey(action.contactId))
            is StartAction.EditContact -> backStack.add(ContactEditorKey(action.contactId, editorSession++))
            StartAction.NewContact -> backStack.add(ContactEditorKey(null, editorSession++))
            StartAction.PickContact -> pickMode = true
            StartAction.ShowFavorites -> showFavorites = true
            is StartAction.ImportVCard -> {
                importViewModel.prepare(action.text)
                backStack.add(ImportPreviewKey)
            }
        }
    }

    // Непрозрачная подложка: прозрачные корни панелей не должны светить фоном окна.
    val sectionDestination = sectionDestination(backStack)
    val isMediumOrWider =
        windowAdaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(
            WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
        )
    val showRail = showNavigationRail(isMediumOrWider = isMediumOrWider)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (showRail) {
                HomeNavigationRail(
                    current = sectionDestination,
                    onSelect = { navigateToTopLevel(backStack, it) },
                )
            }
            NavDisplay(
                modifier = Modifier.weight(1f),
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberResultEventBusNavEntryDecorator(),
                    ),
                sceneStrategies = listOf(listDetailStrategy),
                transitionSpec = { contactsTransitionSpec().invoke(this) },
                popTransitionSpec = { contactsPopTransitionSpec().invoke(this) },
                predictivePopTransitionSpec = { contactsPredictivePopTransitionSpec().invoke(this, it) },
                entryProvider =
                    entryProvider {
                        entry<ContactsListKey>(
                            metadata =
                                ListDetailSceneStrategy.listPane(
                                    sceneKey = SCENE_CONTACTS,
                                    detailPlaceholder = {
                                        EmptyState(
                                            icon = Icons.Filled.Contacts,
                                            title = stringResource(R.string.contact_select_prompt),
                                        )
                                    },
                                ),
                        ) {
                            ResultEffect<EditorResult> { result ->
                                scope.launch {
                                    listSnackbarHostState.showSnackbar(editorResultMessage(result))
                                }
                            }
                            ContactsScreen(
                                showFavorites = showFavorites,
                                snackbarHostState = listSnackbarHostState,
                                onNavigation = { action ->
                                    handleContactsNavigation(
                                        action = action,
                                        backStack = backStack,
                                        pickMode = pickMode,
                                        context = context,
                                        editorSession = editorSession,
                                    )
                                    editorSession++
                                },
                                onImportPreviewReady = {
                                    backStack.add(ImportPreviewKey)
                                },
                            )
                        }
                        entry<ImportPreviewKey> {
                            ImportPreviewScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                onDone = dropUnlessResumed { backStack.removeLastOrNull() },
                            )
                        }
                        entry<GroupsKey>(
                            metadata =
                                ListDetailSceneStrategy.listPane(
                                    sceneKey = SCENE_GROUPS,
                                    detailPlaceholder = {
                                        EmptyState(
                                            icon = Icons.AutoMirrored.Filled.Label,
                                            title = stringResource(R.string.group_select_prompt),
                                        )
                                    },
                                ),
                        ) {
                            GroupsScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                showBackButton = !showRail,
                                onGroupClick = { groupId -> backStack.add(GroupDetailKey(groupId)) },
                            )
                        }
                        entry<GroupDetailKey>(
                            metadata = ListDetailSceneStrategy.detailPane(sceneKey = SCENE_GROUPS),
                        ) { key ->
                            GroupDetailScreen(
                                groupId = key.groupId,
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                onContactClick = { contactId -> navigateToDetails(backStack, contactId) },
                            )
                        }
                        entry<DuplicatesKey>(
                            metadata =
                                ListDetailSceneStrategy.listPane(
                                    sceneKey = SCENE_DUPLICATES,
                                    detailPlaceholder = {
                                        EmptyState(
                                            icon = Icons.Filled.Merge,
                                            title = stringResource(R.string.duplicates_select_prompt),
                                        )
                                    },
                                ),
                        ) {
                            DuplicatesScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                showBackButton = !showRail,
                                onReview = { targetId, sourceIds ->
                                    backStack.add(DuplicateReviewKey(targetId, sourceIds))
                                },
                                viewModel = duplicatesViewModel,
                            )
                        }
                        entry<DuplicateReviewKey>(
                            metadata = ListDetailSceneStrategy.detailPane(sceneKey = SCENE_DUPLICATES),
                        ) { key ->
                            DuplicateReviewScreen(
                                targetId = key.targetId,
                                sourceIds = key.sourceIds,
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                viewModel = duplicatesViewModel,
                            )
                        }
                        entry<RecentsKey> {
                            RecentsScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                showBackButton = !showRail,
                                onContactClick = { contactId ->
                                    navigateToDetails(backStack, contactId)
                                },
                            )
                        }
                        entry<SettingsKey> {
                            SettingsScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                showBackButton = !showRail,
                                onRestartRequired = onRestartRequired,
                                onWidgetsClicked = { backStack.add(WidgetsSettingsKey) },
                                onLanguageClicked = { backStack.add(LanguageKey) },
                                onLicensesClicked = { backStack.add(LicensesKey) },
                                onSwipeActionsClicked = { backStack.add(SwipeActionsKey) },
                            )
                        }
                        entry<LanguageKey> {
                            LanguageScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                onRestartRequired = onRestartRequired,
                            )
                        }
                        entry<SwipeActionsKey> {
                            SwipeActionsScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                            )
                        }
                        entry<WidgetsSettingsKey> {
                            WidgetsSettingsScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                            )
                        }
                        entry<LicensesKey> {
                            LicensesScreen(
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                            )
                        }
                        entry<ContactDetailsKey>(
                            metadata = ListDetailSceneStrategy.detailPane(sceneKey = SCENE_CONTACTS),
                        ) { key ->
                            ResultEffect<EditorResult> { result ->
                                scope.launch {
                                    detailsSnackbarHostState.showSnackbar(editorResultMessage(result))
                                }
                            }
                            ContactDetailsScreen(
                                contactId = key.contactId,
                                snackbarHostState = detailsSnackbarHostState,
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                                onEdit = { backStack.add(ContactEditorKey(key.contactId, editorSession++)) },
                            )
                        }
                        entry<ContactEditorKey> { key ->
                            ContactEditorScreen(
                                contactId = key.contactId,
                                sessionId = key.sessionId,
                                resultBus = LocalResultEventBus.current,
                                onDone = { backStack.removeLastOrNull() },
                                onBack = dropUnlessResumed { backStack.removeLastOrNull() },
                            )
                        }
                    },
            )
        }
    }
}

/** Рейл верхнеуровневых разделов: только для средних и широких окон. */
@Composable
internal fun HomeNavigationRail(
    current: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
) {
    NavigationRail(modifier = Modifier.testTag("navigation_rail")) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationRailItem(
                selected = destination == current,
                onClick = { onSelect(destination) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null,
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.labelRes),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag("rail_${destination.name.lowercase()}"),
            )
        }
    }
}

/** Переходы экрана списка: контакт, добавление, группы, дубликаты, недавние и настройки. */
private fun handleContactsNavigation(
    action: ContactsNavigationAction,
    backStack: MutableList<NavKey>,
    pickMode: Boolean,
    context: Context,
    editorSession: Long,
) {
    when (action) {
        is ContactsNavigationAction.ContactClicked ->
            if (pickMode) {
                // Режим выбора: отдаём контакт запросившей программе.
                context.pickContactResult(action.contactId)
            } else {
                navigateToDetails(backStack, action.contactId)
            }
        ContactsNavigationAction.AddClicked -> backStack.add(ContactEditorKey(null, editorSession))
        ContactsNavigationAction.ManageGroupsClicked -> backStack.add(GroupsKey)
        ContactsNavigationAction.DuplicatesClicked -> backStack.add(DuplicatesKey)
        ContactsNavigationAction.RecentsClicked -> backStack.add(RecentsKey)
        ContactsNavigationAction.SettingsClicked -> backStack.add(SettingsKey)
        is ContactsNavigationAction.ProfileClicked -> navigateToDetails(backStack, action.contactId)
    }
}
