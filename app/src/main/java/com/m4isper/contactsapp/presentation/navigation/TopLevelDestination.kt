package com.m4isper.contactsapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Merge
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.ui.theme.BrandIcons

/** Верхнеуровневые разделы приложения: на широких окнах доступны из рейла. */
internal enum class TopLevelDestination(
    val key: NavKey,
    val labelRes: Int,
    val icon: ImageVector,
) {
    Contacts(ContactsListKey, R.string.app_name, Icons.Filled.Contacts),
    Groups(GroupsKey, R.string.groups_title, Icons.AutoMirrored.Filled.Label),
    Recents(RecentsKey, R.string.recents_title, Icons.Filled.History),
    Duplicates(DuplicatesKey, R.string.duplicates_title, Icons.Filled.Merge),
    Settings(SettingsKey, R.string.settings_menu, BrandIcons.Settings),
}

internal fun topLevelDestinationOf(key: NavKey?): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { it.key == key }

/**
 * Раздел, в котором находится пользователь: последний верхнеуровневый ключ в стеке.
 * На деталях контакта или группы стек заканчивается не разделом, но рейл
 * продолжает показывать, где мы находимся.
 */
internal fun sectionDestination(backStack: List<NavKey>): TopLevelDestination? =
    backStack.asReversed().firstNotNullOfOrNull { topLevelDestinationOf(it) }

/**
 * Рейл — часть каркаса приложения, а не списка: на средних и широких окнах он
 * остаётся на месте и в деталях. Иначе при открытии контакта весь макет прыгает
 * влево на ширину рейла, а раздел приходится искать заново.
 */
internal fun showNavigationRail(isMediumOrWider: Boolean): Boolean = isMediumOrWider

/**
 * Переключение раздела: стек сжимается до корня, чтобы переходы внутри
 * раздела не копились, а назад с раздела ведёт на список контактов.
 */
internal fun navigateToTopLevel(
    backStack: MutableList<NavKey>,
    destination: TopLevelDestination,
) {
    while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    if (destination != TopLevelDestination.Contacts) backStack.add(destination.key)
}
