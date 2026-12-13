package com.m4isper.contactsapp.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.m4isper.contactsapp.domain.model.group.GroupLayout
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Порядок групп в общем хранилище кастомизации: строка ключей через [SEPARATOR].
 * Ключи, которых больше нет в телефонной книге, остаются в хвосте и не мешают.
 */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class GroupLayoutDataSourceImpl(
    private val context: Context,
) : GroupLayoutDataSource {
    override val layout: Flow<GroupLayout> =
        context.groupCustomizationDataStore.data
            .map { preferences ->
                GroupLayout(
                    order =
                        preferences[GROUP_ORDER]
                            .orEmpty()
                            .split(SEPARATOR)
                            .filter(String::isNotEmpty),
                    hidden = preferences[GROUP_HIDDEN].orEmpty(),
                    pinned = preferences[GROUP_PINNED].orEmpty(),
                )
            }.distinctUntilChanged()

    override suspend fun setOrder(order: List<String>) {
        context.groupCustomizationDataStore.edit { preferences ->
            preferences[GROUP_ORDER] = order.joinToString(SEPARATOR.toString())
        }
    }

    override suspend fun setPinned(
        key: String,
        pinned: Boolean,
    ) {
        context.groupCustomizationDataStore.edit { preferences ->
            val current = preferences[GROUP_PINNED].orEmpty()
            preferences[GROUP_PINNED] = if (pinned) current + key else current - key
        }
    }

    override suspend fun setHidden(
        key: String,
        hidden: Boolean,
    ) {
        context.groupCustomizationDataStore.edit { preferences ->
            val current = preferences[GROUP_HIDDEN].orEmpty()
            preferences[GROUP_HIDDEN] = if (hidden) current + key else current - key
        }
    }
}
