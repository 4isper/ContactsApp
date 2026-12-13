package com.m4isper.contactsapp.presentation.shortcuts

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.m4isper.contactsapp.ContactsApp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.contact.normalizeContactText
import com.m4isper.contactsapp.presentation.settings.withAppLanguage

/**
 * Ярлыки на долгом нажатии иконки: до трёх избранных с набором номера.
 * Открывают диалер, а не звонят сразу: разрешение на звонок и подтверждение
 * остаются за приложением, ярлык не должен звонить от случайного касания.
 */
object FavoriteShortcuts {
    private const val MAX_SHORTCUTS = 3

    suspend fun update(
        context: Context,
        favoriteIds: Set<Long>,
    ) {
        val app = context.applicationContext
        val graph = (app as? ContactsApp)?.appGraph ?: return
        val localized = app.withAppLanguage()
        val summaries =
            graph
                .getContactSummaries(favoriteIds)
                .sortedBy { normalizeContactText(it.name) }
                .take(MAX_SHORTCUTS)
        val shortcuts =
            summaries.mapNotNull { summary ->
                val phone = summary.phone ?: return@mapNotNull null
                ShortcutInfoCompat
                    .Builder(app, "call_${summary.contactId}")
                    .setShortLabel(summary.name)
                    .setLongLabel(localized.getString(R.string.shortcut_call, summary.name))
                    .setIcon(IconCompat.createWithResource(app, R.drawable.ic_shortcut_call))
                    .setIntent(dialIntent(phone))
                    .build()
            }
        ShortcutManagerCompat.setDynamicShortcuts(app, shortcuts)
    }

    private fun dialIntent(phone: String): Intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}"))
}
