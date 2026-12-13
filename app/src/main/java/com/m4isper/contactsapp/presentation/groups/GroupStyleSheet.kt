package com.m4isper.contactsapp.presentation.groups

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.group.GroupColor
import com.m4isper.contactsapp.domain.model.group.GroupIcon
import com.m4isper.contactsapp.domain.model.group.GroupStyle
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.components.GroupStyleBadge
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import com.m4isper.contactsapp.ui.theme.toColor
import com.m4isper.contactsapp.ui.theme.toImageVector

/**
 * Шесть колонок: двенадцать цветов дают два ряда, тридцать иконок — пять, без сирот.
 * Кружки крупнее (48 dp), а ряд растягивается на всю ширину — пустоты справа не остаётся.
 */
private const val COLOR_COLUMNS = 6
private const val ICON_COLUMNS = 6

private val SwatchSize = 48.dp
private const val ICON_IN_SWATCH_SCALE = 0.5f
private const val CHECK_IN_MARK_SCALE = 0.7f
private val MARK_RING_WIDTH = 2.dp
private val SelectionMarkSize = 16.dp

/** На широком экране лист не должен растягиваться: палитре хватает 420 dp. */
private val SheetContentMaxWidth = 420.dp

/**
 * Оформление группы: цвет и иконка. Лист работает с черновиком — изменения применяются
 * по «Done», а не по каждому тапу, поэтому случайное нажатие можно отменить.
 * Превью в шапке показывает метку так, как она будет выглядеть в списке.
 */
@Composable
internal fun GroupStyleSheet(
    groupTitle: String,
    draft: GroupStyle,
    onDraftChange: (GroupStyle) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalSpacing.current
    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = SheetContentMaxWidth)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GroupStyleBadge(style = draft)
                Column(modifier = Modifier.padding(start = spacing.m)) {
                    Text(
                        text = stringResource(R.string.settings_appearance),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = groupTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("group_style_title"),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { onDraftChange(GroupStyle()) },
                    enabled = draft != GroupStyle(),
                    modifier = Modifier.testTag("group_style_reset"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = stringResource(R.string.action_reset),
                    )
                }
            }

            SectionHeader(text = stringResource(R.string.group_color))
            SwatchRows {
                GroupColor.entries.chunked(COLOR_COLUMNS).forEach { rowColors ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        rowColors.forEach { color ->
                            ColorSwatch(
                                color = color,
                                selected = color == draft.color,
                                onClick = { onDraftChange(draft.copy(color = color)) },
                            )
                        }
                    }
                }
            }

            SectionHeader(text = stringResource(R.string.group_icon_section))
            SwatchRows {
                IconOptions.chunked(ICON_COLUMNS).forEach { rowIcons ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        rowIcons.forEach { icon ->
                            IconSwatch(
                                icon = icon,
                                color = draft.color,
                                selected = icon == draft.icon,
                                onClick = { onDraftChange(draft.copy(icon = icon)) },
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.End,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.m),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("group_style_cancel"),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                TextButton(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("group_style_confirm"),
                ) {
                    Text(stringResource(R.string.action_done))
                }
            }
        }
    }
}

/** Ряды свотчей с одинаковым вертикальным шагом: без него кружки липнут друг к другу. */
@Composable
private fun SwatchRows(content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LocalSpacing.current.s)) {
        content()
    }
}

/** Первым идёт «без иконки»: это тоже осознанный выбор, а не пустое место. */
private val IconOptions: List<GroupIcon?> = listOf(null) + GroupIcon.entries

@Composable
private fun SectionHeader(text: String) {
    val spacing = LocalSpacing.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier
                .padding(top = spacing.m, bottom = spacing.s)
                .semantics { heading() },
    )
}

@Composable
private fun ColorSwatch(
    color: GroupColor,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = color.toColor()
    val description = stringResource(color.labelRes())
    Box(modifier = Modifier.size(SwatchSize)) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .testTag("group_color_${color.name.lowercase()}")
                    .clip(CircleShape)
                    .background(tint)
                    .clickable(onClick = onClick)
                    .semantics {
                        contentDescription = description
                        this.selected = selected
                        role = Role.RadioButton
                    },
        )
        SelectionMark(visible = selected, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
private fun IconSwatch(
    icon: GroupIcon?,
    color: GroupColor,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = color.toColor()
    val description = stringResource(icon?.labelRes() ?: R.string.group_icon_none)
    Box(modifier = Modifier.size(SwatchSize)) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .testTag("group_icon_${icon?.name?.lowercase() ?: "none"}")
                    .clip(CircleShape)
                    .background(
                        if (icon == null) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            tint.copy(alpha = 0.16f)
                        },
                    ).clickable(onClick = onClick)
                    .semantics {
                        contentDescription = description
                        this.selected = selected
                        role = Role.RadioButton
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon?.toImageVector() ?: Icons.Filled.Block,
                contentDescription = null,
                tint =
                    if (icon == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        tint
                    },
                modifier = Modifier.size(SwatchSize * ICON_IN_SWATCH_SCALE),
            )
        }
        SelectionMark(visible = selected, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

/** Единая отметка выбора: одинаковый бейдж и у цвета, и у иконки. */
@Composable
private fun SelectionMark(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    // Кольцо цвета листа отделяет бейдж от тёмных кружков, иначе он сливается с фоном.
    Box(
        modifier =
            modifier
                .size(SelectionMarkSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(SelectionMarkSize - MARK_RING_WIDTH)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(SelectionMarkSize * CHECK_IN_MARK_SCALE),
            )
        }
    }
}

private val ColorLabels: Map<GroupColor, Int> =
    mapOf(
        GroupColor.BLUE to R.string.group_color_blue,
        GroupColor.CYAN to R.string.group_color_cyan,
        GroupColor.TEAL to R.string.group_color_teal,
        GroupColor.GREEN to R.string.group_color_green,
        GroupColor.LIME to R.string.group_color_lime,
        GroupColor.AMBER to R.string.group_color_amber,
        GroupColor.ORANGE to R.string.group_color_orange,
        GroupColor.RED to R.string.group_color_red,
        GroupColor.PINK to R.string.group_color_pink,
        GroupColor.PURPLE to R.string.group_color_purple,
        GroupColor.BROWN to R.string.group_color_brown,
        GroupColor.GRAY to R.string.group_color_gray,
    )

private fun GroupColor.labelRes(): Int = ColorLabels.getValue(this)

private val IconLabels: Map<GroupIcon, Int> =
    mapOf(
        GroupIcon.LABEL to R.string.group_icon_label,
        GroupIcon.STAR to R.string.group_icon_star,
        GroupIcon.HEART to R.string.group_icon_heart,
        GroupIcon.FAMILY to R.string.group_icon_family,
        GroupIcon.HOME to R.string.group_icon_home,
        GroupIcon.WORK to R.string.group_icon_work,
        GroupIcon.SCHOOL to R.string.group_icon_school,
        GroupIcon.BANK to R.string.group_icon_bank,
        GroupIcon.SHOPPING to R.string.group_icon_shopping,
        GroupIcon.MEDICAL to R.string.group_icon_medical,
        GroupIcon.SPORT to R.string.group_icon_sport,
        GroupIcon.FITNESS to R.string.group_icon_fitness,
        GroupIcon.TRAVEL to R.string.group_icon_travel,
        GroupIcon.CAR to R.string.group_icon_car,
        GroupIcon.FOOD to R.string.group_icon_food,
        GroupIcon.MUSIC to R.string.group_icon_music,
        GroupIcon.GAME to R.string.group_icon_game,
        GroupIcon.BOOK to R.string.group_icon_book,
        GroupIcon.GIFT to R.string.group_icon_gift,
        GroupIcon.CAKE to R.string.group_icon_cake,
        GroupIcon.CALL to R.string.group_icon_call,
        GroupIcon.MESSAGE to R.string.group_icon_message,
        GroupIcon.MAIL to R.string.group_icon_mail,
        GroupIcon.VIDEO to R.string.group_icon_video,
        GroupIcon.VOICE to R.string.group_icon_voice,
        GroupIcon.PHOTO to R.string.group_icon_photo,
        GroupIcon.CALENDAR to R.string.group_icon_calendar,
        GroupIcon.NOTE to R.string.group_icon_note,
        GroupIcon.PET to R.string.group_icon_pet,
    )

private fun GroupIcon.labelRes(): Int = IconLabels.getValue(this)
