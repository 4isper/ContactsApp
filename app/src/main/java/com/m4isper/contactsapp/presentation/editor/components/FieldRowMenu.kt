package com.m4isper.contactsapp.presentation.editor.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.ui.components.AppMenu
import com.m4isper.contactsapp.ui.components.AppMenuDivider
import com.m4isper.contactsapp.ui.components.AppMenuItem
import com.m4isper.contactsapp.ui.components.menuAnchorSemantics
import com.m4isper.contactsapp.ui.components.rememberAppMenuState

/** Действия строки за одним меню: основное значение, порядок и удаление. */
@Composable
internal fun FieldRowMenu(
    prefix: String,
    rowId: Long,
    isPrimary: Boolean = false,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    canRemove: Boolean = true,
    deleteLabel: String,
    onSetPrimary: (() -> Unit)? = null,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    val menu = rememberAppMenuState()
    Box {
        IconButton(
            onClick = menu::open,
            modifier =
                Modifier
                    .size(40.dp)
                    .menuAnchorSemantics(menu.expanded)
                    .testTag("editor_${prefix}_more_$rowId"),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.editor_row_actions),
                modifier = Modifier.size(20.dp),
            )
        }
        AppMenu(
            expanded = menu.expanded,
            onDismissRequest = menu::close,
        ) {
            if (onSetPrimary != null) {
                AppMenuItem(
                    text =
                        stringResource(
                            if (isPrimary) R.string.editor_primary_value else R.string.editor_make_primary,
                        ),
                    onClick = {
                        onSetPrimary()
                        menu.close()
                    },
                    enabled = !isPrimary,
                    selected = isPrimary,
                    modifier = Modifier.testTag("editor_${prefix}_primary_$rowId"),
                )
                AppMenuDivider()
            }
            if (onMoveUp != null) {
                AppMenuItem(
                    text = stringResource(R.string.action_move_up),
                    onClick = {
                        onMoveUp()
                        menu.close()
                    },
                    icon = Icons.Filled.KeyboardArrowUp,
                    enabled = canMoveUp,
                    modifier = Modifier.testTag("editor_${prefix}_up_$rowId"),
                )
            }
            if (onMoveDown != null) {
                AppMenuItem(
                    text = stringResource(R.string.action_move_down),
                    onClick = {
                        onMoveDown()
                        menu.close()
                    },
                    icon = Icons.Filled.KeyboardArrowDown,
                    enabled = canMoveDown,
                    modifier = Modifier.testTag("editor_${prefix}_down_$rowId"),
                )
            }
            if (onRemove != null && canRemove) {
                if (onMoveUp != null || onMoveDown != null) AppMenuDivider()
                AppMenuItem(
                    text = deleteLabel,
                    onClick = {
                        onRemove()
                        menu.close()
                    },
                    icon = Icons.Filled.Delete,
                    destructive = true,
                    modifier = Modifier.testTag("editor_${prefix}_delete_$rowId"),
                )
            }
        }
    }
}

/** Удаление пустой необязательной строки остаётся на виду, без раскрытия меню. */
@Composable
internal fun DeleteFieldButton(
    testTag: String,
    label: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .size(40.dp)
                .testTag(testTag),
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
    }
}
