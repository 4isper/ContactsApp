package com.m4isper.contactsapp.data.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

/**
 * Одно хранилище на всю локальную кастомизацию групп: цвет и иконка, порядок, закрепление.
 * Провайдер контактов такие поля не умеет, поэтому всё лежит в DataStore.
 * Имя файла оставлено прежним: стили, сохранённые до появления порядка, не теряются.
 */
internal val Context.groupCustomizationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "group_styles",
)

internal val GROUP_STYLES = stringSetPreferencesKey("group_styles")
internal val GROUP_ORDER = stringPreferencesKey("group_order")
internal val GROUP_PINNED = stringSetPreferencesKey("group_pinned")
internal val GROUP_HIDDEN = stringSetPreferencesKey("group_hidden")

/** Разделитель полей записи: в названии группы его быть не может, но ключ всё равно чистим. */
internal const val SEPARATOR = '\u001F'
