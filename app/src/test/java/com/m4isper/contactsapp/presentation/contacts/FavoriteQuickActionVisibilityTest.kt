package com.m4isper.contactsapp.presentation.contacts

import com.m4isper.contactsapp.presentation.contacts.components.favoriteQuickActionVisible
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoriteQuickActionVisibilityTest {
    @Test
    fun `visible when the list has 411 dp at normal font scale`() {
        assertTrue(favoriteQuickActionVisible(availableWidthDp = 411, fontScale = 1f))
    }

    @Test
    fun `collapses at 360 dp where the name budget is short`() {
        // 360 − 228 = 132 dp < 136: имя под звездой ужмётся сильнее допустимого.
        assertFalse(favoriteQuickActionVisible(availableWidthDp = 360, fontScale = 1f))
    }

    @Test
    fun `collapses at 320 dp and 2x font scale`() {
        assertFalse(favoriteQuickActionVisible(availableWidthDp = 320, fontScale = 2f))
    }

    @Test
    fun `moderate font scale keeps the quick action on a wide list`() {
        assertTrue(favoriteQuickActionVisible(availableWidthDp = 852, fontScale = 2f))
    }

    @Test
    fun `large font scale collapses the quick action even on wide lists`() {
        assertFalse(favoriteQuickActionVisible(availableWidthDp = 852, fontScale = 5f))
    }

    @Test
    fun `scroller column is part of the row chrome`() {
        // 228 включает 48 dp колонки скроллера: без неё на 360 видимая ширина имени
        // была бы 180, а с ней — 132.
        assertFalse(favoriteQuickActionVisible(availableWidthDp = 228 + 135, fontScale = 1f))
        assertTrue(favoriteQuickActionVisible(availableWidthDp = 228 + 136, fontScale = 1f))
    }

    @Test
    fun `a two pane list pane is narrower than the window`() {
        // Фолдер 851 dp с рейлом: панели list-detail достаётся ~300 dp, и звезда
        // не помещается, хотя окно широкое.
        assertFalse(favoriteQuickActionVisible(availableWidthDp = 300, fontScale = 1f))
    }
}
