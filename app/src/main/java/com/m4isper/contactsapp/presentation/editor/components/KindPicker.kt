package com.m4isper.contactsapp.presentation.editor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.components.menuAnchorSemantics
import com.m4isper.contactsapp.ui.components.rememberAppMenuState
import com.m4isper.contactsapp.ui.theme.LocalSpacing

/** Сколько типов помещается в ряд: девять пунктов читаются как сетка 2×5, без прокрутки. */
private const val KIND_COLUMNS = 2

/**
 * Компактный вид поля: ярлык и выбор типа. Список открывается листом снизу, а не меню у ярлыка:
 * у телефона девять типов, и меню на пол-экрана перекрывало шапку формы и закрывало клавиатуру.
 * Лист показывает все варианты сразу и оставляет шапку на виду.
 */
@Composable
internal fun <T> KindPicker(
    current: T,
    options: List<T>,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    val picker = rememberAppMenuState()
    Box {
        TextButton(
            onClick = picker::open,
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier.menuAnchorSemantics(picker.expanded),
        ) {
            Text(
                text = label(current),
                style = MaterialTheme.typography.labelLarge,
                // Не primary: девять синих подписей на форме спорили с настоящими акцентами.
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        if (picker.expanded) {
            AppBottomSheet(onDismissRequest = picker::close) {
                KindOptionsGrid(
                    current = current,
                    options = options,
                    label = label,
                    onSelect = { option ->
                        onSelect(option)
                        picker.close()
                    },
                )
            }
        }
    }
}

@Composable
private fun <T> KindOptionsGrid(
    current: T,
    options: List<T>,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    val spacing = LocalSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        options.chunked(KIND_COLUMNS).forEachIndexed { rowIndex, rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                rowOptions.forEachIndexed { columnIndex, option ->
                    val optionLabel = label(option)
                    FilterChip(
                        selected = option == current,
                        onClick = { onSelect(option) },
                        shape = MaterialTheme.shapes.medium,
                        label = {
                            Text(
                                text = optionLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon =
                            if (option == current) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                null
                            },
                        modifier =
                            Modifier
                                .weight(1f)
                                .testTag("kind_option_${rowIndex * KIND_COLUMNS + columnIndex}"),
                    )
                }
                // Нечётное число вариантов: пустая половина ряда, чтобы чипы не растягивались.
                if (rowOptions.size < KIND_COLUMNS) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
