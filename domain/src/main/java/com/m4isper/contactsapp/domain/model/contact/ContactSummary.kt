package com.m4isper.contactsapp.domain.model.contact

/**
 * Лёгкая карточка контакта: только то, что видно в строке списка или виджета.
 * Полный [ContactDetails] тянет все data-строки контакта и стоит три запроса
 * к провайдеру, а пачку таких карточек можно собрать одной-двумя выборками.
 */
data class ContactSummary(
    val contactId: Long,
    val name: String,
    val phone: String?,
    val email: String?,
    /** Части структурированного имени: по ним виджет переставляет имя и фамилию. */
    val nameParts: NameParts? = null,
)
