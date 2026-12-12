package com.m4isper.contactsapp.presentation.editor.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

/**
 * Состояние перетаскивания строки формы: смещение за пальцем и высота строки.
 * Обмен с соседом происходит, когда пройдена половина высоты, — тогда же
 * смещение компенсируется, чтобы строка не прыгала под пальцем.
 */
internal class FieldDragState(
    private val canMoveUp: () -> Boolean,
    private val canMoveDown: () -> Boolean,
    private val onMoveUp: () -> Unit,
    private val onMoveDown: () -> Unit,
) {
    var offset by mutableFloatStateOf(0f)
        private set

    var height by mutableFloatStateOf(0f)
        private set

    var isDragging by mutableStateOf(false)
        private set

    fun onMeasured(heightPx: Int) {
        height = heightPx.toFloat()
    }

    fun start() {
        isDragging = true
        offset = 0f
    }

    fun drag(dy: Float) {
        offset += dy
        // За границу списка строку не выпускаем.
        if (!canMoveUp() && offset < 0f) offset = 0f
        if (!canMoveDown() && offset > 0f) offset = 0f
        when (dragSwapDirection(offset, height, canMoveUp(), canMoveDown())) {
            -1 -> {
                onMoveUp()
                offset += height
            }
            1 -> {
                onMoveDown()
                offset -= height
            }
        }
    }

    fun end() {
        isDragging = false
        offset = 0f
    }
}

@Composable
internal fun rememberFieldDragState(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
): FieldDragState {
    val upAvailable = rememberUpdatedState(canMoveUp)
    val downAvailable = rememberUpdatedState(canMoveDown)
    val moveUp = rememberUpdatedState(onMoveUp)
    val moveDown = rememberUpdatedState(onMoveDown)
    return remember {
        FieldDragState(
            canMoveUp = { upAvailable.value },
            canMoveDown = { downAvailable.value },
            onMoveUp = { moveUp.value() },
            onMoveDown = { moveDown.value() },
        )
    }
}
