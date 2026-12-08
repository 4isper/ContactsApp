package com.m4isper.contactsapp.presentation.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal val Context.widgetStateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "widget_state",
)

/**
 * Состояние экземпляров виджетов с выбором: какую группу показывает виджет группы,
 * какого контакта — карточка. Id экземпляра стабилен между перезапусками, ключ — он.
 */
object GroupWidgetState {
    private fun key(id: GlanceId) = stringPreferencesKey("group_$id")

    suspend fun groupId(
        context: Context,
        id: GlanceId,
    ): Long? =
        context.widgetStateDataStore
            .data
            .first()
            .get(key(id))
            ?.toLongOrNull()

    suspend fun setGroupId(
        context: Context,
        id: GlanceId,
        groupId: Long,
    ) {
        context.widgetStateDataStore.edit { preferences -> preferences[key(id)] = groupId.toString() }
    }

    suspend fun clear(
        context: Context,
        id: GlanceId,
    ) {
        context.widgetStateDataStore.edit { preferences -> preferences.remove(key(id)) }
    }
}

/** Выбранный контакт для карточки на главном экране. */
object ContactWidgetState {
    private fun key(id: GlanceId) = stringPreferencesKey("contact_$id")

    suspend fun contactId(
        context: Context,
        id: GlanceId,
    ): Long? =
        context.widgetStateDataStore
            .data
            .first()
            .get(key(id))
            ?.toLongOrNull()

    suspend fun setContactId(
        context: Context,
        id: GlanceId,
        contactId: Long,
    ) {
        context.widgetStateDataStore.edit { preferences -> preferences[key(id)] = contactId.toString() }
    }

    suspend fun clear(
        context: Context,
        id: GlanceId,
    ) {
        context.widgetStateDataStore.edit { preferences -> preferences.remove(key(id)) }
    }
}

/** До четырёх контактов для быстрого набора: хранятся одной строкой через запятую. */
object QuickDialWidgetState {
    private const val SEPARATOR = ","

    private fun key(id: GlanceId) = stringPreferencesKey("quick_$id")

    suspend fun contactIds(
        context: Context,
        id: GlanceId,
    ): List<Long> =
        context.widgetStateDataStore
            .data
            .first()
            .get(key(id))
            ?.split(SEPARATOR)
            ?.mapNotNull { it.toLongOrNull() }
            .orEmpty()

    suspend fun setContactIds(
        context: Context,
        id: GlanceId,
        contactIds: List<Long>,
    ) {
        context.widgetStateDataStore.edit { preferences ->
            preferences[key(id)] = contactIds.joinToString(SEPARATOR)
        }
    }

    suspend fun clear(
        context: Context,
        id: GlanceId,
    ) {
        context.widgetStateDataStore.edit { preferences -> preferences.remove(key(id)) }
    }
}

/**
 * Чистит состояние удалённых экземпляров, если убран последний экземпляр виджета.
 * Провайдер передаёт свою функцию очистки: ключ у каждого вида свой.
 */
internal fun clearStateOnDelete(
    context: Context,
    providerClass: Class<out AppWidgetProvider>,
    appWidgetIds: IntArray,
    clear: suspend (Context, GlanceId) -> Unit,
) {
    val manager = AppWidgetManager.getInstance(context)
    if (manager.getAppWidgetIds(ComponentName(context, providerClass)).isNotEmpty()) return
    CoroutineScope(Dispatchers.IO).launch {
        appWidgetIds.forEach { widgetId ->
            runCatching { clear(context, GlanceAppWidgetManager(context).getGlanceIdBy(widgetId)) }
                // Экземпляр мог исчезнуть между удалением и очисткой: чистить нечего.
                .getOrElse { }
        }
    }
}
