package com.m4isper.contactsapp.presentation.editor.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.contacts.displayName
import com.m4isper.contactsapp.domain.model.contact.ContactDetails
import com.m4isper.contactsapp.ui.components.LocalNameOrder
import com.m4isper.contactsapp.ui.theme.LocalSpacing

/**
 * Предупреждение о дубле: похожие контакты и выбор — сохранить всё равно или отменить.
 */
@Composable
internal fun SimilarContactsDialog(
    contacts: List<ContactDetails>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalSpacing.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.editor_duplicate_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.editor_duplicate_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
                // Ограниченная высота: длинный список похожих контактов скроллится,
                // а кнопки диалога остаются на экране.
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    items(contacts, key = { it.contactId }) { contact ->
                        Text(
                            text = contact.displayName(LocalNameOrder.current),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = spacing.s),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("editor_duplicate_confirm"),
            ) {
                Text(stringResource(R.string.editor_duplicate_save_anyway))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        modifier = Modifier.testTag("editor_duplicate_dialog"),
    )
}
