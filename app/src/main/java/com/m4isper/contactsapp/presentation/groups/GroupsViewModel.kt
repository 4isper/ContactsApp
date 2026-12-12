package com.m4isper.contactsapp.presentation.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m4isper.contactsapp.domain.model.common.AppError
import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.group.GroupLayout
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.domain.model.group.sortedByLayout
import com.m4isper.contactsapp.domain.model.group.styleKey
import com.m4isper.contactsapp.domain.usecase.groups.CreateGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.DeleteGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.GetGroupMembershipUseCase
import com.m4isper.contactsapp.domain.usecase.groups.GetGroupsUseCase
import com.m4isper.contactsapp.domain.usecase.groups.ObserveGroupLayoutUseCase
import com.m4isper.contactsapp.domain.usecase.groups.ObserveGroupStylesUseCase
import com.m4isper.contactsapp.domain.usecase.groups.RenameGroupUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupHiddenUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupOrderUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupPinnedUseCase
import com.m4isper.contactsapp.domain.usecase.groups.SetGroupStyleUseCase
import com.m4isper.contactsapp.presentation.common.Loadable
import com.m4isper.contactsapp.presentation.common.safeCall
import com.m4isper.contactsapp.presentation.contacts.SUBSCRIBE_TIMEOUT_MILLIS
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val GROUPS_TAG = "GroupsScreen"

/** Строка списка групп: сама метка, число контактов и локальное оформление. */
data class GroupItem(
    val group: ContactGroup,
    val contactCount: Int,
    val style: GroupStyle? = null,
    val hidden: Boolean = false,
    val pinned: Boolean = false,
)

data class GroupsUiState(
    val content: Loadable<List<GroupItem>> = Loadable.Loading,
    val isBusy: Boolean = false,
    val error: AppError? = null,
)

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class GroupsViewModel(
    private val getGroupsUseCase: GetGroupsUseCase,
    private val getMembershipUseCase: GetGroupMembershipUseCase,
    private val createGroupUseCase: CreateGroupUseCase,
    private val renameGroupUseCase: RenameGroupUseCase,
    private val deleteGroupUseCase: DeleteGroupUseCase,
    private val observeGroupStylesUseCase: ObserveGroupStylesUseCase,
    private val setGroupStyleUseCase: SetGroupStyleUseCase,
    private val observeGroupLayoutUseCase: ObserveGroupLayoutUseCase,
    private val setGroupOrderUseCase: SetGroupOrderUseCase,
    private val setGroupHiddenUseCase: SetGroupHiddenUseCase,
    private val setGroupPinnedUseCase: SetGroupPinnedUseCase,
) : ViewModel() {
    private val content = MutableStateFlow<Loadable<List<GroupItem>>>(Loadable.Loading)
    private val isBusy = MutableStateFlow(false)
    private val error = MutableStateFlow<AppError?>(null)
    private val styles = observeGroupStylesUseCase()
    private val layout = observeGroupLayoutUseCase()

    val uiState: StateFlow<GroupsUiState> =
        combine(content, styles, layout, isBusy, error) { loadable, styleByKey, order, busy, failure ->
            GroupsUiState(content = loadable.withCustomization(styleByKey, order), isBusy = busy, error = failure)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(SUBSCRIBE_TIMEOUT_MILLIS),
            initialValue = GroupsUiState(),
        )

    // Catch-all осознанный: любая ошибка загрузки превращается в Error-стейт.
    fun load() {
        viewModelScope.launch {
            safeCall(GROUPS_TAG, "load groups failed") {
                val items = groupItems(getGroupsUseCase(), getMembershipUseCase())
                content.value = if (items.isEmpty()) Loadable.Empty else Loadable.Content(items)
            }.onFailure { failure ->
                content.value = Loadable.Error(AppError.from(failure))
            }
        }
    }

    fun onCreate(title: String) = mutate { createGroupUseCase(title) }

    fun onRename(
        group: ContactGroup,
        title: String,
    ) = mutate {
        // Оформление привязано к названию: переносим метку на новый ключ, иначе она потеряется.
        val style = styles.first()[group.styleKey()]
        renameGroupUseCase(group.id, title)
        if (style != null) {
            setGroupStyleUseCase(group.copy(title = title), style)
            setGroupStyleUseCase(group, null)
        }
    }

    fun onDelete(groupId: Long) = mutate { deleteGroupUseCase(groupId) }

    fun onStyleChange(
        group: ContactGroup,
        style: GroupStyle?,
    ) {
        viewModelScope.launch {
            safeCall(GROUPS_TAG, "group style failed") {
                setGroupStyleUseCase(group, style)
            }.onFailure { failure -> error.value = AppError.from(failure) }
        }
    }

    /** Закрепляет группу наверху или снимает закрепление. */
    fun onTogglePinned(
        group: ContactGroup,
        pinned: Boolean,
    ) {
        viewModelScope.launch {
            safeCall(GROUPS_TAG, "group pin failed") {
                setGroupPinnedUseCase(group, pinned)
            }.onFailure { failure -> error.value = AppError.from(failure) }
        }
    }

    /** Прячет группу из фильтров, не удаляя её из телефонной книги. */
    fun onToggleHidden(
        group: ContactGroup,
        hidden: Boolean,
    ) {
        viewModelScope.launch {
            safeCall(GROUPS_TAG, "group visibility failed") {
                setGroupHiddenUseCase(group, hidden)
            }.onFailure { failure -> error.value = AppError.from(failure) }
        }
    }

    /** Сохраняет порядок после перетаскивания: список приходит уже в нужной последовательности. */
    fun onReorder(groups: List<ContactGroup>) {
        viewModelScope.launch {
            val currentLayout = layout.first()
            val keys = groups.map { it.styleKey() }
            // Ключи удалённых групп не теряем: они остаются в хвосте порядка.
            val rest = currentLayout.order.filterNot { it in keys }
            safeCall(GROUPS_TAG, "group order failed") {
                setGroupOrderUseCase(keys + rest)
            }.onFailure { failure -> error.value = AppError.from(failure) }
        }
    }

    /** Двигает группу на [delta] позиций: порядок сохраняется целиком, одиночных «вверх» нет. */
    fun onMove(
        group: ContactGroup,
        delta: Int,
    ) {
        viewModelScope.launch {
            val items = (content.value as? Loadable.Content)?.data ?: return@launch
            val currentLayout = layout.first()
            val ordered = items.sortedByLayout(currentLayout) { it.group.styleKey() }
            val from = ordered.indexOfFirst { it.group.id == group.id }
            val to = from + delta
            if (from < 0 || to !in ordered.indices) return@launch
            // Через границу закрепления не двигаем: закреплённые всегда сверху.
            val target = ordered[to].group.styleKey()
            if ((target in currentLayout.pinned) != (group.styleKey() in currentLayout.pinned)) return@launch
            val reordered = ordered.toMutableList().apply { add(to, removeAt(from)) }
            val keys = reordered.map { it.group.styleKey() }
            // Ключи удалённых групп не теряем: они остаются в хвосте порядка.
            val rest = currentLayout.order.filterNot { it in keys }
            safeCall(GROUPS_TAG, "group order failed") {
                setGroupOrderUseCase(keys + rest)
            }.onFailure { failure -> error.value = AppError.from(failure) }
        }
    }

    fun onErrorHandled() {
        error.value = null
    }

    // Catch-all осознанный: ошибка изменения показывается тостом, список перезагружается.
    private fun mutate(block: suspend () -> Unit) {
        if (isBusy.value) return
        viewModelScope.launch {
            isBusy.value = true
            try {
                safeCall(GROUPS_TAG, "group mutation failed") {
                    block()
                }.onFailure { failure ->
                    error.value = AppError.from(failure)
                }
            } finally {
                isBusy.value = false
            }
            load()
        }
    }
}

/** Подмешивает локальное оформление и раскладывает строки в сохранённом порядке. */
private fun Loadable<List<GroupItem>>.withCustomization(
    styles: Map<String, GroupStyle>,
    layout: GroupLayout,
): Loadable<List<GroupItem>> =
    when (this) {
        is Loadable.Content ->
            Loadable.Content(
                data
                    .map {
                        val key = it.group.styleKey()
                        it.copy(
                            style = styles[key],
                            hidden = key in layout.hidden,
                            pinned = key in layout.pinned,
                        )
                    }.sortedByLayout(layout) { it.group.styleKey() },
            )
        else -> this
    }

/** Число контактов на группу по карте членства contactId → группы. */
internal fun groupItems(
    groups: List<ContactGroup>,
    membership: Map<Long, Set<Long>>,
): List<GroupItem> {
    val counts = mutableMapOf<Long, Int>()
    membership.values.forEach { groupIds ->
        groupIds.forEach { groupId -> counts[groupId] = (counts[groupId] ?: 0) + 1 }
    }
    return groups.map { group -> GroupItem(group = group, contactCount = counts[group.id] ?: 0) }
}
