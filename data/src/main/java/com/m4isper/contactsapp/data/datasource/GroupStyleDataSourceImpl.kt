package com.m4isper.contactsapp.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.m4isper.contactsapp.domain.model.group.GroupColor
import com.m4isper.contactsapp.domain.model.group.GroupIcon
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Оформление групп в DataStore. Провайдер контактов не умеет хранить цвет и иконку,
 * поэтому метка остаётся на устройстве: переустановка приложения её не сохранит.
 */
@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class GroupStyleDataSourceImpl(
    private val context: Context,
) : GroupStyleDataSource {
    override val styles: Flow<Map<String, GroupStyle>> =
        context.groupCustomizationDataStore.data
            .map { preferences -> preferences[GROUP_STYLES].orEmpty().mapNotNull(::decode).toMap() }
            .distinctUntilChanged()

    override suspend fun setStyle(
        key: String,
        style: GroupStyle?,
    ) {
        val safeKey = key.replace(SEPARATOR, ' ')
        context.groupCustomizationDataStore.edit { preferences ->
            val others =
                preferences[GROUP_STYLES]
                    .orEmpty()
                    .filterNot { it.startsWith("$safeKey$SEPARATOR") }
                    .toSet()
            preferences[GROUP_STYLES] = if (style == null) others else others + encode(safeKey, style)
        }
    }
}

private fun encode(
    key: String,
    style: GroupStyle,
): String = "$key$SEPARATOR${style.color.name}$SEPARATOR${style.icon?.name.orEmpty()}"

private fun decode(raw: String): Pair<String, GroupStyle>? {
    val parts = raw.split(SEPARATOR, limit = 3)
    if (parts.size < 2) return null
    val color = GroupColor.entries.firstOrNull { it.name == parts[1] } ?: return null
    val icon =
        parts
            .getOrNull(2)
            ?.takeIf(String::isNotEmpty)
            ?.let { name -> GroupIcon.entries.firstOrNull { it.name == name } }
    return parts[0] to GroupStyle(color = color, icon = icon)
}
