package com.m4isper.contactsapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.domain.model.group.GroupColor
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.ui.theme.toColor
import com.m4isper.contactsapp.ui.theme.toImageVector

/** Иконка занимает 80% слота, точка — 42%: метка читается и в меню, и на чипе. */
private const val ICON_SCALE = 0.8f
private const val DOT_SCALE = 0.42f

/** Круг метки: иконка или точка в цвете группы. */
@Composable
internal fun GroupStyleMarker(
    style: GroupStyle,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val color = style.color.toColor()
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        val icon = style.icon
        if (icon != null) {
            Icon(
                imageVector = icon.toImageVector(),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(size * ICON_SCALE),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .size(size * DOT_SCALE)
                        .clip(CircleShape)
                        .background(color),
            )
        }
    }
}

/**
 * Бейдж метки как в списке групп: тонированный круг с иконкой или точкой.
 * [withEditAffordance] рисует карандаш — иначе кружок читается как индикатор, а не кнопка.
 */
@Composable
internal fun GroupStyleBadge(
    style: GroupStyle?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    withEditAffordance: Boolean = false,
) {
    val color = (style?.color ?: GroupColor.GRAY).toColor()
    val icon = style?.icon
    Box(modifier = modifier.size(size)) {
        Box(
            modifier =
                Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(color.copy(alpha = BADGE_FILL_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon.toImageVector(),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(size * BADGE_ICON_SCALE),
                )
            } else {
                Box(
                    modifier =
                        Modifier
                            .size(size * BADGE_DOT_SCALE)
                            .clip(CircleShape)
                            .background(color),
                )
            }
        }
        if (withEditAffordance) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(size * EDIT_BADGE_SCALE)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(size * EDIT_ICON_SCALE),
                )
            }
        }
    }
}

private const val BADGE_FILL_ALPHA = 0.16f
private const val BADGE_ICON_SCALE = 0.5f
private const val BADGE_DOT_SCALE = 0.3f
private const val EDIT_BADGE_SCALE = 0.42f
private const val EDIT_ICON_SCALE = 0.26f
