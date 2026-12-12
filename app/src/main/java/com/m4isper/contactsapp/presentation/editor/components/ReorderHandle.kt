package com.m4isper.contactsapp.presentation.editor.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R

/** Доля высоты строки, после которой она меняется местами с соседом. */
private const val SWAP_FRACTION = 0.5f

/**
 * Направление обмена: -1 вверх, +1 вниз, 0 — половину строки ещё не прошли
 * или хода в эту сторону нет.
 */
internal fun dragSwapDirection(
    offsetPx: Float,
    rowHeightPx: Float,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
): Int {
    if (rowHeightPx <= 0f) return 0
    val threshold = rowHeightPx * SWAP_FRACTION
    return when {
        offsetPx <= -threshold && canMoveUp -> -1
        offsetPx >= threshold && canMoveDown -> 1
        else -> 0
    }
}

/**
 * Ручка порядка. Перетаскивание отдаёт смещение наружу: строка сама следует за пальцем,
 * а родитель решает, когда менять её местами с соседом. Для TalkBack оставлены
 * те же перемещения пользовательскими действиями.
 */
@Composable
internal fun ReorderHandle(
    testTag: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragStart: () -> Unit = {},
    onDrag: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onDragCancel: () -> Unit = {},
) {
    val reorderLabel = stringResource(R.string.editor_reorder_handle)
    val moveUpLabel = stringResource(R.string.action_move_up)
    val moveDownLabel = stringResource(R.string.action_move_down)
    val moveUp by rememberUpdatedState(onMoveUp)
    val moveDown by rememberUpdatedState(onMoveDown)
    val dragStart by rememberUpdatedState(onDragStart)
    val drag by rememberUpdatedState(onDrag)
    val dragEnd by rememberUpdatedState(onDragEnd)
    val dragCancel by rememberUpdatedState(onDragCancel)
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(40.dp)
                .testTag(testTag)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { dragStart() },
                        onDragEnd = { dragEnd() },
                        onDragCancel = { dragCancel() },
                    ) { change, dragAmount ->
                        change.consume()
                        drag(dragAmount.y)
                    }
                }.semantics {
                    contentDescription = reorderLabel
                    customActions =
                        buildList {
                            if (canMoveUp) {
                                add(
                                    CustomAccessibilityAction(moveUpLabel) {
                                        onMoveUp()
                                        true
                                    },
                                )
                            }
                            if (canMoveDown) {
                                add(
                                    CustomAccessibilityAction(moveDownLabel) {
                                        onMoveDown()
                                        true
                                    },
                                )
                            }
                        }
                },
    ) {
        Icon(
            imageVector = Icons.Filled.DragIndicator,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
