package com.m4isper.contactsapp.presentation.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle

/** Порог из канона: ниже 180 dp шапка отдаёт место списку. */
internal val TITLE_BAR_MIN_HEIGHT = 180.dp

/**
 * Платформенный id экземпляра — он нужен только чтобы открыть configure-активити
 * с `EXTRA_APPWIDGET_ID`. `AppWidgetId.appWidgetId` помечен как library-private,
 * публичный путь — [GlanceAppWidgetManager.getAppWidgetId].
 */
internal fun appWidgetIdOrNull(
    context: Context,
    id: GlanceId,
): Int? = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrNull()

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
