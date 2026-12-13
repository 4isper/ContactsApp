package com.m4isper.contactsapp.presentation.editor

/** Итог правки, который редактор возвращает предыдущему экрану через Nav3 ResultEventBus. */
internal sealed interface EditorResult {
    data object Saved : EditorResult

    data object Deleted : EditorResult
}
