package com.m4isper.contactsapp.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.ui.components.clampedPan
import com.m4isper.contactsapp.ui.theme.LocalSpacing

private const val MAX_ZOOM = 4f

private const val DOUBLE_TAP_ZOOM = 2.5f

/** Размер ещё не измерен или картинка ещё не загрузилась. */
private val IntSize.isEmptySize: Boolean
    get() = width == 0 || height == 0

/**
 * Фото контакта на весь экран: пинч и двойной тап увеличивают, перетаскивание двигает.
 * Тап по незазумленному фото или кнопка закрытия возвращают в карточку.
 */
@Composable
internal fun ContactPhotoDialog(
    name: String,
    photoUri: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val spacing = LocalSpacing.current
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var imageSize by remember(photoUri) { mutableStateOf(IntSize.Zero) }
    var zoom by remember(photoUri) { mutableFloatStateOf(1f) }
    var pan by remember(photoUri) { mutableStateOf(Offset.Zero) }

    // Вписывание картинки в экран: по нему считаются границы пана, как в кропе фото.
    val fit =
        if (viewport.isEmptySize || imageSize.isEmptySize) {
            1f
        } else {
            minOf(
                viewport.width.toFloat() / imageSize.width,
                viewport.height.toFloat() / imageSize.height,
            )
        }
    val request =
        remember(photoUri, context) {
            ImageRequest
                .Builder(context)
                .data(photoUri)
                .crossfade(true)
                .build()
        }

    Dialog(
        onDismissRequest = onDismiss,
        // Фото на весь экран: чёрный фон уходит под системные панели, а крестик
        // держится ниже строки статуса.
        properties =
            DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .onSizeChanged { viewport = it }
                    .pointerInput(photoUri) {
                        detectTapGestures(
                            onTap = {
                                if (zoom > 1f) {
                                    zoom = 1f
                                    pan = Offset.Zero
                                } else {
                                    onDismiss()
                                }
                            },
                            onDoubleTap = {
                                zoom = if (zoom > 1f) 1f else DOUBLE_TAP_ZOOM
                                pan = Offset.Zero
                            },
                        )
                    }.pointerInput(photoUri, fit) {
                        detectTransformGestures { _, drag, gestureZoom, _ ->
                            val target = (zoom * gestureZoom).coerceIn(1f, MAX_ZOOM)
                            zoom = target
                            pan =
                                if (target == 1f) {
                                    Offset.Zero
                                } else {
                                    clampedPan(pan, drag, imageSize.width, imageSize.height, fit * target, viewport)
                                }
                        }
                    }.testTag("photo_viewer"),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = request,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                onSuccess = { state ->
                    imageSize = IntSize(state.result.image.width, state.result.image.height)
                },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = pan.x
                            translationY = pan.y
                        },
            )
            IconButton(
                onClick = onDismiss,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(spacing.m)
                        // Подложка под крестиком: на светлом фото белая иконка иначе теряется.
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        .testTag("photo_viewer_close"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = Color.White,
                )
            }
        }
    }
}
