package com.m4isper.contactsapp.presentation.settings

import android.content.Context
import androidx.biometric.BiometricManager

/**
 * Биометрия доступна: на устройстве зарегистрированы отпечатки или лицо.
 * Хэш PIN остаётся корнем доверия — биометрия только снимает блокировку UI.
 */
internal fun biometricsAvailable(context: Context): Boolean =
    BiometricManager
        .from(context)
        .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS
