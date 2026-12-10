package com.m4isper.contactsapp.presentation.details

import android.app.Activity
import android.graphics.Bitmap
import android.view.View
import android.view.ViewParent
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.presentation.common.share.qrCodeBitmap
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.components.AppLoadingIndicator
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val QrPreviewSize = 240.dp

private val QrCardPadding = 8.dp

private val QrHintPadding = 12.dp

/**
 * Показывает QR-код контакта в нижнем листе: второй телефон сканирует его обычной камерой.
 * Кодирование идёт в фоне, поэтому лист сначала показывает заглушку.
 */
@Composable
internal fun QrPreviewSheet(
    contactName: String,
    vCardText: String,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
    encode: suspend (String) -> Bitmap? = { withContext(Dispatchers.Default) { qrCodeBitmap(it) } },
) {
    val spacing = LocalSpacing.current
    var bitmap by remember(vCardText) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(vCardText) { mutableStateOf(true) }

    LaunchedEffect(vCardText) {
        isLoading = true
        bitmap = encode(vCardText)
        isLoading = false
    }

    // Второй телефон сканирует код с этого экрана: держим яркость максимальной
    // и не даём экрану погаснуть, пока лист открыт.
    KeepScreenBright()

    AppBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("qr_preview_dialog"),
    ) {
        Text(
            text = contactName,
            style = MaterialTheme.typography.titleLarge,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = spacing.m),
        ) {
            QrCard {
                when {
                    isLoading ->
                        AppLoadingIndicator(
                            color = Color.Black,
                            trackColor = Color.Black.copy(alpha = 0.12f),
                            modifier = Modifier.testTag("qr_preview_placeholder"),
                        )

                    bitmap == null ->
                        Text(
                            text = stringResource(R.string.share_failed),
                            textAlign = TextAlign.Center,
                        )

                    else ->
                        Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = null,
                            modifier =
                                Modifier
                                    .size(QrPreviewSize)
                                    .testTag("qr_preview_image"),
                        )
                }
            }
            Text(
                text = stringResource(R.string.qr_scan_hint),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = QrHintPadding),
            )
        }
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = spacing.s),
        ) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("qr_preview_close"),
            ) {
                Text(stringResource(R.string.action_close))
            }
            if (bitmap != null) {
                TextButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("qr_preview_share"),
                ) {
                    Text(stringResource(R.string.qr_preview_share))
                }
            }
        }
    }
}

/** Белая подложка: тихая зона кодера не обрезается, контраст не зависит от темы. */
@Composable
private fun QrCard(content: @Composable () -> Unit) {
    Box(
        modifier =
            Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(Color.White)
                .padding(QrCardPadding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Максимальная яркость и запрет засыпания, пока открыт лист с кодом. */
@Composable
private fun KeepScreenBright() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.findWindow()
        if (window == null) {
            onDispose { /* нечего возвращать */ }
        } else {
            val previousBrightness = window.attributes.screenBrightness
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window.attributes = window.attributes.apply { screenBrightness = 1f }
            onDispose {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                window.attributes = window.attributes.apply { screenBrightness = previousBrightness }
            }
        }
    }
}

/** У нижнего листа своё окно: поднимаемся по иерархии до него. */
private fun View.findWindow(): Window? {
    var node: ViewParent? = parent
    while (node != null) {
        if (node is DialogWindowProvider) return node.window
        node = node.parent
    }
    return (context as? Activity)?.window
}
