package com.m4isper.contactsapp.domain.model.settings

/**
 * Действие, которое выполняет свайп по карточке контакта.
 * [NONE] выключает направление: жест не срабатывает и подсветка не появляется.
 */
enum class SwipeAction {
    CALL,
    SMS,
    EMAIL,
    NONE,
    ;

    companion object {
        /** Свайп от начала строки по умолчанию открывает СМС. */
        val DEFAULT_START = SMS

        /** Свайп от конца строки по умолчанию звонит. */
        val DEFAULT_END = CALL
    }
}
