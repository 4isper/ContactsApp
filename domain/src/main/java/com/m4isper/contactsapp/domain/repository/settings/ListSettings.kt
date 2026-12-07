package com.m4isper.contactsapp.domain.repository.settings

import com.m4isper.contactsapp.domain.model.settings.ContactSortOrder
import com.m4isper.contactsapp.domain.model.settings.ListDensity
import com.m4isper.contactsapp.domain.model.settings.NameOrder

/** Список контактов: порядок, плотность и избранные сверху. */
interface ListSettings {
    suspend fun setSortOrder(order: ContactSortOrder)

    /** Порядок частей имени в списках и карточках. */
    suspend fun setNameOrder(order: NameOrder)

    suspend fun setListDensity(density: ListDensity)

    suspend fun setFavoritesFirst(enabled: Boolean)
}
