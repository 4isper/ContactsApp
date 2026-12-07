package com.m4isper.contactsapp.presentation.widget

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.AppWidgetId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.MainActivity
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.contacts.formatContactName
import com.m4isper.contactsapp.domain.model.contact.ContactSummary
import com.m4isper.contactsapp.domain.model.contact.normalizeContactText
import com.m4isper.contactsapp.domain.model.settings.NameOrder
import com.m4isper.contactsapp.presentation.common.format.ltrIsolated
import com.m4isper.contactsapp.presentation.intent.ACTION_SHOW_FAVORITES
import com.m4isper.contactsapp.presentation.settings.withAppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Виджет на главном экране: показывает избранные контакты и открывает карточку
 * по нажатию. Данные читаются из репозиториев, поэтому виджет работает без запуска
 * интерфейса приложения. Реализован на Jetpack Glance по каноническому layout'у
 * «action list»: заголовок, скроллящийся список строк и пустое состояние.
 */
class ContactsWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = ContactsGlanceWidget()

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                val pending = goAsync()
                val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
                scope.launch {
                    try {
                        glanceAppWidget.updateAll(context)
                    } finally {
                        pending.finish()
                    }
                }
            }

            // Виджет появился или обновился: держим задачу на изменения контактов.
            AppWidgetManager.ACTION_APPWIDGET_UPDATE,
            AppWidgetManager.ACTION_APPWIDGET_ENABLED,
            -> WidgetContentTriggers.schedule(context)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Последний экземпляр убрали — следить за контактами больше незачем.
        WidgetContentTriggers.cancel(context)
    }

    companion object {
        /** Виджет просит обновить данные: например, после изменения избранного. */
        const val ACTION_REFRESH = "com.m4isper.contactsapp.action.REFRESH_WIDGET"

        /** Есть ли на экране хотя бы один экземпляр виджета. */
        fun hasWidgets(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, ContactsWidgetProvider::class.java)
            return manager.getAppWidgetIds(component).isNotEmpty()
        }

        /** Обновить все экземпляры виджета: вызывается из приложения. */
        fun refresh(context: Context) {
            // Превью в списке виджетов обновляем вместе с данными, но не чаще раза в час.
            WidgetPreviews.publishIfStale(context)
            if (!hasWidgets(context)) return
            // Небольшая пауза: избранное должно успеть сохраниться до перерисовки.
            Handler(Looper.getMainLooper()).postDelayed(
                {
                    context.sendBroadcast(
                        Intent(context, ContactsWidgetProvider::class.java).setAction(ACTION_REFRESH),
                    )
                },
                REFRESH_DELAY_MILLIS,
            )
        }

        /** Пауза перед перерисовкой виджета: ждём записи избранного. */
        private const val REFRESH_DELAY_MILLIS = 500L

        /**
         * Glance не перерисовывает виджет при смене локали, поэтому заголовок остался бы
         * на прежнем языке до следующего обновления данных. Сверяем язык при старте.
         */
        fun refreshIfLanguageChanged(context: Context) {
            val locales = context.resources.configuration.locales
            val language = locales[0].toLanguageTag()
            val preferences = context.getSharedPreferences(LANGUAGE_PREFERENCES_NAME, Context.MODE_PRIVATE)
            if (preferences.getString(KEY_WIDGET_LANGUAGE, null) == language) return
            preferences.edit { putString(KEY_WIDGET_LANGUAGE, language) }
            refresh(context)
        }

        private const val LANGUAGE_PREFERENCES_NAME = "widget_locale"
        private const val KEY_WIDGET_LANGUAGE = "language"
    }
}

/** Содержимое виджета избранного: Glance-реализация канонического action list. */
class ContactsGlanceWidget : GlanceAppWidget() {
    // Exact: одна отрисовка под фактический размер, без набора view на каждый брекет.
    override val sizeMode: SizeMode = SizeMode.Exact

    // Превью: две ширины и высота штатного 2×2 — иначе шапка в превью скрылась бы
    // из-за порога 180 dp и картинка не совпадала бы с виджетом на экране.
    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(
            setOf(DpSize(180.dp, 196.dp), DpSize(360.dp, 196.dp)),
        )

    /** Сгенерированное превью (Android 15+) рисует тот же контент с реальными избранными. */
    override suspend fun providePreview(
        context: Context,
        appWidgetId: Int,
    ) {
        provideGlance(context, AppWidgetId(appWidgetId))
    }

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val state = loadFavorites(context)
        // Строки резолвим до композиции: Glance не перестраивает composition
        // при смене конфигурации, поэтому LocalContext внутри был бы stale.
        // Язык — приложения, а не системы: приложение умеет переключать его само.
        val localized = context.withAppLanguage()
        val title = localized.getString(R.string.widget_title)
        val emptyText = localized.getString(R.string.widget_empty)
        val noPermission = localized.getString(R.string.widget_no_permission)
        val noPermissionHint = localized.getString(R.string.widget_no_permission_hint)
        val openApp =
            Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        val openFavorites =
            Intent(context, MainActivity::class.java).apply {
                action = ACTION_SHOW_FAVORITES
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        provideContent {
            GlanceTheme {
                // Канон: на низком виджете шапка отдаёт место списку.
                val showTitleBar = LocalSize.current.height >= TITLE_BAR_MIN_HEIGHT
                FavoritesWidgetContent(
                    state = state,
                    title = title,
                    emptyText = emptyText,
                    noPermission = noPermission,
                    noPermissionHint = noPermissionHint,
                    packageName = context.packageName,
                    openApp = openApp,
                    openFavorites = openFavorites,
                    showTitleBar = showTitleBar,
                )
            }
        }
    }

    /**
     * Данные виджета: список, пусто или нет доступа. Без разрешения список пуст,
     * но показывать «нет избранных» нельзя — это разные состояния.
     */
    private suspend fun loadFavorites(context: Context): FavoritesState {
        val permission = Manifest.permission.READ_CONTACTS
        if (context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            return FavoritesState.NoPermission
        }
        val graph = (context.applicationContext as? ContactsApp)?.appGraph
        val settings = graph?.observeSettings()?.first()
        val hideNumbers = settings?.widgetHideNumbers ?: false
        val nameOrder = settings?.nameOrder ?: NameOrder.SYSTEM
        val favorites =
            graph
                ?.let { graph ->
                    graph
                        .getContactSummaries(graph.observeFavorites().first())
                        .map { summary ->
                            summary.copy(
                                name = formatContactName(summary.name, summary.nameParts, nameOrder),
                            )
                        }.sortedBy { normalizeContactText(it.name) }
                }.orEmpty()
        return if (favorites.isEmpty()) {
            FavoritesState.Empty
        } else {
            FavoritesState.Content(favorites, hideNumbers)
        }
    }
}

/** Порог из канона: ниже 180 dp шапка отдаёт место списку. */
internal val TITLE_BAR_MIN_HEIGHT = 180.dp

/** Состояние содержимого виджета: данные, пустой список или нет доступа к контактам. */
private sealed interface FavoritesState {
    data class Content(
        val favorites: List<ContactSummary>,
        /** Настройка приватности: на главном экране только имена. */
        val hideNumbers: Boolean,
    ) : FavoritesState

    data object Empty : FavoritesState

    data object NoPermission : FavoritesState
}

/**
 * Сгенерированные превью для списка виджетов (Android 15+): система рисует
 * композицию [ContactsGlanceWidget.providePreview], поэтому превью показывает
 * настоящие избранные, тему и язык приложения. Публикация ограничена системой
 * (примерно два раза в час), поэтому не чаще раза в час и по нашей стороне.
 */
object WidgetPreviews {
    private const val PREFERENCES_NAME = "widget_previews"
    private const val KEY_PUBLISHED_AT = "published_at"
    private const val KEY_APP_UPDATE_TIME = "app_update_time"
    private const val REPUBLISH_INTERVAL_MILLIS = 60 * 60 * 1000L

    /** Превью публикуются для всех виджетов: иначе в списке один живой, остальные — картинки. */
    private val PREVIEW_PROVIDERS =
        listOf(
            ContactsWidgetProvider::class,
            BirthdaysWidgetProvider::class,
            GroupWidgetProvider::class,
            ContactCardWidgetProvider::class,
            QuickDialWidgetProvider::class,
        )

    fun publishIfStale(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        val app = context.applicationContext
        val preferences = app.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val updateTime = app.packageUpdateTime()
        val now = System.currentTimeMillis()
        val publishedAt = preferences.getLong(KEY_PUBLISHED_AT, 0L)
        // Обновление приложения сбрасывает опубликованное превью, поэтому одного
        // времени публикации мало: сверяем ещё и время установки пакета.
        val publishedForThisVersion = preferences.getLong(KEY_APP_UPDATE_TIME, 0L) == updateTime
        if (publishedForThisVersion && now - publishedAt < REPUBLISH_INTERVAL_MILLIS) return
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            val manager = GlanceAppWidgetManager(app)
            val results = PREVIEW_PROVIDERS.map { provider -> manager.setWidgetPreviews(provider) }
            if (results.all { result -> result == GlanceAppWidgetManager.SET_WIDGET_PREVIEWS_RESULT_SUCCESS }) {
                preferences.edit {
                    putLong(KEY_PUBLISHED_AT, now)
                    putLong(KEY_APP_UPDATE_TIME, updateTime)
                }
            }
        }
    }

    private fun Context.packageUpdateTime(): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0)).lastUpdateTime
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0).lastUpdateTime
        }
}

@Composable
private fun FavoritesWidgetContent(
    state: FavoritesState,
    title: String,
    emptyText: String,
    noPermission: String,
    noPermissionHint: String,
    packageName: String,
    openApp: Intent,
    openFavorites: Intent,
    showTitleBar: Boolean,
) {
    Scaffold(
        backgroundColor = GlanceTheme.colors.widgetBackground,
        titleBar =
            if (showTitleBar) {
                {
                    TitleBar(
                        startIcon = androidx.glance.ImageProvider(R.drawable.ic_favorite),
                        title = title,
                        // Шапка ведёт в избранное: из виджета есть путь в приложение.
                        modifier = GlanceModifier.clickable(actionStartActivity(openFavorites)),
                    )
                }
            } else {
                null
            },
    ) {
        when (state) {
            FavoritesState.NoPermission ->
                WidgetMessage(
                    text = noPermission,
                    hint = noPermissionHint,
                    action = actionStartActivity(openApp),
                )

            FavoritesState.Empty ->
                WidgetMessage(
                    text = emptyText,
                    action = actionStartActivity(openApp),
                )

            is FavoritesState.Content ->
                FavoritesList(state.favorites, state.hideNumbers, packageName)
        }
    }
}

/** Пустое состояние и состояние без доступа: тап в любом месте открывает приложение. */
@Composable
internal fun WidgetMessage(
    text: String,
    action: Action,
    hint: String? = null,
) {
    Box(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .clickable(action)
                .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                style =
                    TextStyle(
                        fontWeight = FontWeight.Medium,
                        color = GlanceTheme.colors.onSurface,
                        textAlign = TextAlign.Center,
                    ),
            )
            if (hint != null) {
                Text(
                    text = hint,
                    style =
                        TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        ),
                )
            }
        }
    }
}

@Composable
private fun FavoritesList(
    favorites: List<ContactSummary>,
    hideNumbers: Boolean,
    packageName: String,
) {
    // Канонический скроллящийся список: содержимое обрезается по скруглению контейнера.
    Box(modifier = GlanceModifier.fillMaxSize().cornerRadius(16.dp)) {
        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
            items(favorites) { contact ->
                FavoriteRow(contact, hideNumbers, packageName)
            }
        }
    }
}

/**
 * Строка избранного: имя и номер/почта, нажатие открывает карточку контакта.
 * Геометрия канонического action list: карточка с отступом 12 dp, внутренние 12 dp,
 * радиус 16 dp; между карточками реальный зазор 4 dp (внешний Box без фона).
 */
@Composable
private fun FavoriteRow(
    contact: ContactSummary,
    hideNumbers: Boolean,
    packageName: String,
) {
    val supporting =
        if (hideNumbers) {
            null
        } else {
            (contact.phone ?: contact.email)?.ltrIsolated()
        }
    val description =
        if (supporting != null) {
            "${contact.name}, $supporting"
        } else {
            contact.name
        }
    // Внешний слой только съедает место: фон на нём не рисуется, иначе padding
    // окажется внутри карточки (в Glance фон и padding живут на одном view).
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
                    .clickable(actionStartActivity(contactIntent(packageName, contact.contactId)))
                    .semantics { contentDescription = description }
                    .padding(12.dp),
        ) {
            Column {
                Text(
                    text = contact.name,
                    style =
                        TextStyle(
                            fontWeight = FontWeight.Medium,
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 14.sp,
                        ),
                    maxLines = 1,
                    // Описание строки уже собрано выше: не читаем текст дважды.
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

/** Интент карточки контакта: пакет передаём строкой, не завязываясь на LocalContext. */
internal fun contactIntent(
    packageName: String,
    contactId: Long,
): Intent =
    Intent(
        Intent.ACTION_VIEW,
        Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, contactId.toString()),
    ).apply {
        setPackage(packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
