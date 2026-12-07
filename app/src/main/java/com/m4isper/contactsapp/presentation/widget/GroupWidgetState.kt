package com.m4isper.contactsapp.presentation.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.GlanceId
import kotlinx.coroutines.flow.first

private val Context.widgetStateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "widget_state",
)

/**
 * Состояние экземпляра виджета группы: какую группу показывает.
 * Id экземпляра стабилен между перезапусками, поэтому ключ — он.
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
