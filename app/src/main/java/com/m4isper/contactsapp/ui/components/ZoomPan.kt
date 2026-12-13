package com.m4isper.contactsapp.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

/**
 * Пан с учётом сдвига [drag], зажатый по границам картинки для текущего [scale].
 * [scale] — полный масштаб отрисовки (вписывание × пользовательский зум), в пикселях.
 * Общий для кропа фото в редакторе и просмотра фото в карточке контакта.
 */
internal fun clampedPan(
    pan: Offset,
    drag: Offset,
    bitmapWidth: Int,
    bitmapHeight: Int,
    scale: Float,
    viewport: IntSize,
): Offset {
    val limitX = ((bitmapWidth * scale - viewport.width) / 2f).coerceAtLeast(0f)
    val limitY = ((bitmapHeight * scale - viewport.height) / 2f).coerceAtLeast(0f)
    return Offset(
        x = (pan.x + drag.x).coerceIn(-limitX, limitX),
        y = (pan.y + drag.y).coerceIn(-limitY, limitY),
    )
}
