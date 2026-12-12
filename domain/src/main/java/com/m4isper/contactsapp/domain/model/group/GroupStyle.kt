package com.m4isper.contactsapp.domain.model.group

import com.m4isper.contactsapp.domain.model.contact.ContactGroup
import com.m4isper.contactsapp.domain.model.contact.normalizeContactText

/** Цвет метки: двенадцать оттенков, различимых и в светлой, и в тёмной теме. */
enum class GroupColor {
    BLUE,
    CYAN,
    TEAL,
    GREEN,
    LIME,
    AMBER,
    ORANGE,
    RED,
    PINK,
    PURPLE,
    BROWN,
    GRAY,
}

/** Иконка метки; `null` — только цветная точка. */
enum class GroupIcon {
    LABEL,
    STAR,
    HEART,
    FAMILY,
    HOME,
    WORK,
    SCHOOL,
    BANK,
    SHOPPING,
    MEDICAL,
    SPORT,
    FITNESS,
    TRAVEL,
    CAR,
    FOOD,
    MUSIC,
    GAME,
    BOOK,
    GIFT,
    CAKE,
    CALL,
    MESSAGE,
    MAIL,
    VIDEO,
    VOICE,
    PHOTO,
    CALENDAR,
    NOTE,
    PET,
}

/**
 * Оформление группы. Провайдер контактов не хранит цвет и иконку группы,
 * поэтому метка живёт только на устройстве и не синхронизируется с аккаунтом.
 */
data class GroupStyle(
    val color: GroupColor = GroupColor.GRAY,
    val icon: GroupIcon? = null,
)

/**
 * Ключ оформления: `_id` группы меняется при пересоздании и синхронизации,
 * поэтому привязка идёт к аккаунту и названию, а не к id.
 */
fun ContactGroup.styleKey(): String =
    "${accountType.orEmpty()}|${accountName.orEmpty()}|${normalizeContactText(title)}"
