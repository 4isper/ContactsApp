package com.m4isper.contactsapp.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Шаг установки PIN: сначала код, затем его повтор. */
enum class SetupStage {
    FIRST,
    REPEAT,
}

/**
 * Состояние двухшаговой установки PIN: длина выбирается пользователем, поэтому
 * переход между шагами — по клавише подтверждения. Повтор сверяется сам, как
 * только набрана длина первого кода: отдельная кнопка «Готово» не нужна, а
 * значит нет и тупика, где кнопка молча неактивна при недоборе цифр.
 */
internal class SetupPinEntry {
    var stage: SetupStage by mutableStateOf(SetupStage.FIRST)
        private set
    var pin: String by mutableStateOf("")
        private set

    /** Код с первого шага; на нём же хранится итог установки. */
    var first: String by mutableStateOf("")
        private set
    var shortFlash: Boolean by mutableStateOf(false)
        private set
    var mismatch: Boolean by mutableStateOf(false)
        private set

    /** Пара совпала и достаточно длинна: можно сохранять. */
    val done: Boolean
        get() = stage == SetupStage.REPEAT && pin.isNotEmpty() && pin == first

    /** Добавляет цифру; true — повтор набрал длину первого кода, пора сверять. */
    fun append(digit: Int): Boolean {
        pin = (pin + digit.toString()).take(MAX_PIN_LENGTH)
        // Ввод снимает прошлые подсказки: они относились к предыдущей попытке.
        shortFlash = false
        mismatch = false
        return stage == SetupStage.REPEAT && pin.length == first.length
    }

    fun delete() {
        pin = pin.dropLast(1)
        shortFlash = false
        mismatch = false
    }

    /** Подтверждает первый шаг; false — короче минимума, подсветите подсказку. */
    fun confirmFirst(): Boolean {
        val ok = pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH
        shortFlash = !ok
        if (ok) {
            first = pin
            pin = ""
            stage = SetupStage.REPEAT
        }
        return ok
    }

    /** Сверяет повтор; false — не совпал: ввод очищается, ошибка подсвечивается. */
    fun confirmPair(): Boolean {
        val ok = done
        mismatch = !ok
        if (!ok) pin = ""
        return ok
    }
}
