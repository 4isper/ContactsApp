package com.m4isper.contactsapp.presentation.widget

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.edit
import androidx.glance.appwidget.GlanceAppWidgetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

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
