package com.m4isper.contactsapp.presentation.widget

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.AppWidgetId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.MainActivity
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.ContactSummary
import com.m4isper.contactsapp.domain.model.contact.normalizeContactText
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.flow.first

/**
 * Виджет одной группы: состав выбирается при добавлении экземпляра и хранится
 * в [GroupWidgetState]. Показывает имя и номер, как виджет избранного, и уважает
 * настройку «не показывать номера».
 */
class GroupGlanceWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) = render(context, loadGroup(context, id), (id as? AppWidgetId)?.appWidgetId)

    /**
     * Превью в списке виджетов: берём самую населённую группу, иначе карточка
     * выглядела бы как «группа не выбрана».
     */
    override suspend fun providePreview(
        context: Context,
        widgetCategory: Int,
    ) = render(context, loadPreviewGroup(context), null)

    private suspend fun render(
        context: Context,
        state: GroupState,
        appWidgetId: Int?,
    ) {
        val localized = context.withAppLanguage()
        val noGroup = localized.getString(R.string.group_widget_no_group)
        val noGroupHint = localized.getString(R.string.group_widget_no_group_hint)
        val emptyText = localized.getString(R.string.group_widget_empty)
        val noPermission = localized.getString(R.string.widget_no_permission)
        val noPermissionHint = localized.getString(R.string.widget_no_permission_hint)
        val openApp = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // Лончер не всегда запускает конфигуратор при закреплении: даём вход из самого виджета.
        val chooseGroup =
            appWidgetId?.let { widgetId ->
                Intent(context, GroupWidgetConfigureActivity::class.java)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        provideContent {
            GlanceTheme {
                val showTitleBar = LocalSize.current.height >= TITLE_BAR_MIN_HEIGHT
                GroupContent(
                    state = state,
                    noGroup = noGroup,
                    noGroupHint = noGroupHint,
                    emptyText = emptyText,
                    noPermission = noPermission,
                    noPermissionHint = noPermissionHint,
                    packageName = context.packageName,
                    openApp = openApp,
                    chooseGroup = chooseGroup,
                    showTitleBar = showTitleBar,
                )
            }
        }
    }

    private suspend fun loadGroup(
        context: Context,
        id: GlanceId,
    ): GroupState {
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        if (!granted || graph == null) {
            // Без разрешения список пуст, но это не «группа не выбрана».
            return if (granted) GroupState.NoGroup else GroupState.NoPermission
        }
        val groupId = GroupWidgetState.groupId(context, id)
        val group = groupId?.let { idToFind -> graph.getGroups().firstOrNull { it.id == idToFind } }
        return if (group == null) {
            GroupState.NoGroup
        } else {
            contentOf(graph, group)
        }
    }

    private suspend fun loadPreviewGroup(context: Context): GroupState {
        val granted =
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        if (!granted || graph == null) {
            return if (granted) GroupState.NoGroup else GroupState.NoPermission
        }
        val membership = graph.getGroupMembership()
        val best = graph.getGroups().maxByOrNull { group -> membership.count { group.id in it.value } }
        return if (best == null) GroupState.NoGroup else contentOf(graph, best, membership)
    }

    /** Состав группы и настройка приватности — общие для превью и реальной отрисовки. */
    private suspend fun contentOf(
        graph: com.m4isper.contactsapp.di.AppGraph,
        group: com.m4isper.contactsapp.domain.model.contact.ContactGroup,
        membership: Map<Long, Set<Long>>? = null,
    ): GroupState {
        val memberIds =
            (membership ?: graph.getGroupMembership())
                .filterValues { group.id in it }
                .keys
        val members =
            graph
                .getContactSummaries(memberIds)
                .sortedBy { normalizeContactText(it.name) }
        return if (members.isEmpty()) {
            GroupState.Empty(group.title)
        } else {
            GroupState.Content(group.title, members, graph.observeSettings().first().widgetHideNumbers)
        }
    }
}

/** Данные виджета группы. */
private sealed interface GroupState {
    data class Content(
        val title: String,
        val members: List<ContactSummary>,
        val hideNumbers: Boolean,
    ) : GroupState

    data class Empty(
        val title: String,
    ) : GroupState

    data object NoGroup : GroupState

    data object NoPermission : GroupState
}

@Composable
private fun GroupContent(
    state: GroupState,
    noGroup: String,
    noGroupHint: String,
    emptyText: String,
    noPermission: String,
    noPermissionHint: String,
    packageName: String,
    openApp: Intent,
    chooseGroup: Intent?,
    showTitleBar: Boolean,
) {
    val title =
        when (state) {
            is GroupState.Content -> state.title
            is GroupState.Empty -> state.title
            GroupState.NoGroup, GroupState.NoPermission -> ""
        }
    Scaffold(
        backgroundColor = GlanceTheme.colors.widgetBackground,
        titleBar =
            if (showTitleBar && title.isNotEmpty()) {
                {
                    TitleBar(
                        startIcon = ImageProvider(R.drawable.ic_group),
                        title = title,
                    )
                }
            } else {
                null
            },
    ) {
        when (state) {
            GroupState.NoPermission ->
                WidgetMessage(noPermission, actionStartActivity(openApp), noPermissionHint)

            GroupState.NoGroup ->
                WidgetMessage(
                    text = noGroup,
                    action = actionStartActivity(chooseGroup ?: openApp),
                    hint = noGroupHint,
                )

            is GroupState.Empty ->
                WidgetMessage(emptyText, actionStartActivity(openApp), null)

            is GroupState.Content -> GroupList(state.members, state.hideNumbers, packageName)
        }
    }
}

@Composable
private fun GroupList(
    members: List<ContactSummary>,
    hideNumbers: Boolean,
    packageName: String,
) {
    Box(modifier = GlanceModifier.fillMaxSize().cornerRadius(16.dp)) {
        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
            items(members) { member -> GroupRow(member, hideNumbers, packageName) }
        }
    }
}

/** Строка участника: имя и номер, тап открывает карточку. */
@Composable
private fun GroupRow(
    member: ContactSummary,
    hideNumbers: Boolean,
    packageName: String,
) {
    val supporting =
        if (hideNumbers) {
            null
        } else {
            (member.phone ?: member.email)?.ltrIsolated()
        }
    val description =
        if (supporting != null) {
            "${member.name}, $supporting"
        } else {
            member.name
        }
    Box(
        modifier =
            GlanceModifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
    ) {
        Box(
            modifier =
                GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(16.dp)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .clickable(actionStartActivity(contactIntent(packageName, member.contactId)))
                    .semantics { contentDescription = description }
                    .padding(12.dp),
        ) {
            Column {
                Text(
                    text = member.name,
                    style =
                        TextStyle(
                            fontWeight = FontWeight.Medium,
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 14.sp,
                        ),
                    maxLines = 1,
                    modifier = GlanceModifier.semantics { contentDescription = "" },
                )
                if (supporting != null) {
                    Text(
                        text = supporting,
                        style =
                            TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 12.sp,
                            ),
                        maxLines = 1,
                        modifier = GlanceModifier.semantics { contentDescription = "" },
                    )
                }
            }
        }
    }
}

/** Приёмник: состояние удалённых экземпляров не нужно. */
class GroupWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = GroupGlanceWidget()

    override fun onDeleted(
        context: Context,
        appWidgetIds: IntArray,
    ) {
        super.onDeleted(context, appWidgetIds)
        clearStateOnDelete(context, GroupWidgetProvider::class.java, appWidgetIds, GroupWidgetState::clear)
    }
}
