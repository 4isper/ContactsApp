package com.m4isper.contactsapp.presentation.common.format

/**
 * Номер или адрес внутри текста: изолируем LTR-метками (U+2066 … U+2069).
 * Без этого в раскладке справа налево bidi переставляет знак «+» и группы цифр:
 * «+7 921 000-00-03» показывается как «000-00-… 921 7+».
 */
internal fun String.ltrIsolated(): String = "\u2066$this\u2069"
