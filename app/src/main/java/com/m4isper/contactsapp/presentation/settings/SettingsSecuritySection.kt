package com.m4isper.contactsapp.presentation.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.m4isper.contactsapp.R
import com.m4isper.contactsapp.domain.model.settings.AppSettings
import com.m4isper.contactsapp.presentation.widget.refreshAllWidgets
import com.m4isper.contactsapp.ui.theme.LocalSpacing

/**
 * Безопасность: блокировка, PIN, биометрия и скрытие данных на экране.
 * Листы PIN открывает вызывающий: секция только сообщает, что код надо задать или сменить.
 */
@Composable
internal fun SettingsSecuritySection(
    settings: AppSettings,
    viewModel: SettingsViewModel,
    onSetupPin: () -> Unit,
    onChangePin: () -> Unit,
) {
    val context = LocalContext.current
    val spacing = LocalSpacing.current
    SettingsSection(title = stringResource(R.string.settings_security)) {
        SettingsSwitch(
            icon = Icons.Filled.Lock,
            label = stringResource(R.string.settings_app_lock),
            description = stringResource(R.string.settings_app_lock_desc),
            checked = settings.appLockEnabled,
            onCheckedChange = { enabled ->
                if (enabled) {
                    onSetupPin()
                } else {
                    viewModel.onAppLockChanged(false, "")
                }
            },
            testTag = "app_lock_switch",
        )
        if (settings.appLockEnabled) {
            // Выключенный переключатель уже говорит «выключено»:
            // строка состояния нужна только включённой блокировке.
            SettingsPinState(onChangePin = onChangePin)
        }
        if (biometricsAvailable(context)) {
            SettingsSwitch(
                icon = Icons.Filled.Fingerprint,
                label = stringResource(R.string.settings_app_lock_biometrics),
                description = stringResource(R.string.settings_app_lock_biometrics_desc),
                checked = settings.appLockBiometrics,
                onCheckedChange = viewModel::onAppLockBiometricsChanged,
                testTag = "app_lock_biometrics_switch",
            )
        }
        if (settings.appLockEnabled) {
            // Восстановления PIN нет: пользователь должен знать цену до блокировки.
            Text(
                text = stringResource(R.string.settings_forgot_pin),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .padding(horizontal = spacing.m, vertical = spacing.xs)
                        .testTag("forgot_pin_note"),
            )
        }
        SettingsSwitch(
            icon = Icons.Filled.VisibilityOff,
            label = stringResource(R.string.settings_secure_window),
            description = stringResource(R.string.settings_secure_window_desc),
            checked = settings.secureWindow,
            onCheckedChange = viewModel::onSecureWindowChanged,
            testTag = "secure_window_switch",
        )
        // Виджет читает настройку при перерисовке, поэтому просим его обновиться.
        SettingsSwitch(
            icon = Icons.Filled.Phone,
            label = stringResource(R.string.settings_widget_hide_numbers),
            description = stringResource(R.string.settings_widget_hide_numbers_desc),
            checked = settings.widgetHideNumbers,
            onCheckedChange = { enabled ->
                viewModel.onWidgetHideNumbersChanged(enabled)
                refreshAllWidgets(context)
            },
            testTag = "widget_hide_numbers_switch",
        )
    }
}
