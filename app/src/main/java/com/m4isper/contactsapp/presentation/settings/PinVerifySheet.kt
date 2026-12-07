package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.ui.components.AppBottomSheet
import com.m4isper.contactsapp.ui.theme.LocalSpacing
import kotlinx.coroutines.launch

/**
 * Подтверждение личности перед сменой PIN: текущий код спрашивается до того,
 * как откроется установка нового. Пока идёт проверка, пад приглушён.
 */
@Composable
internal fun PinVerifySheet(
    pinLength: Int,
    verify: suspend (String) -> Boolean,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalSpacing.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val entry =
        remember(pinLength) {
            LockPinEntry(targetLength = pinLength.takeIf { it in MIN_PIN_LENGTH..MAX_PIN_LENGTH })
        }

    val check: () -> Unit = {
        if (entry.beginCheck()) {
            scope.launch {
                val ok = verify(entry.pin)
                entry.finish(ok)
                if (ok) {
                    onVerified()
                } else {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
        } else {
            // Легаси-установка, короткий ввод: не молчим, а просим цифры.
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    AppBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("app_lock_verify_dialog"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.app_lock_current_pin),
                style = MaterialTheme.typography.titleLarge,
            )
            LockPinDots(
                entered = entry.pin.length,
                target = entry.targetLength ?: 0,
            )
            if (entry.failed) {
                Text(
                    text = stringResource(R.string.app_lock_wrong_pin),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier =
                        Modifier
                            .padding(top = spacing.xs)
                            // Ошибка появляется динамически: озвучиваем её.
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .testTag("app_lock_verify_error"),
                )
            }
            Box(
                modifier =
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
            ) {
                LockPinPad(
                    enabled = !entry.checking,
                    onDigit = { digit ->
                        haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                        if (entry.append(digit)) check()
                    },
                    onBackspace = {
                        haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                        entry.delete()
                    },
                    onBiometricRetry = null,
                    onConfirmEntry = if (entry.targetLength == null) check else null,
                )
            }
        }
    }
}
