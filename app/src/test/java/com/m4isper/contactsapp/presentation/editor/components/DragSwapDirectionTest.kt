package com.m4isper.contactsapp.presentation.editor.components

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DragSwapDirectionTest {
    @Test
    fun `does not swap before half of the row`() {
        assertEquals(0, dragSwapDirection(offsetPx = 40f, rowHeightPx = 100f, canMoveUp = true, canMoveDown = true))
    }

    @Test
    fun `swaps up after half of the row`() {
        assertEquals(-1, dragSwapDirection(offsetPx = -50f, rowHeightPx = 100f, canMoveUp = true, canMoveDown = true))
    }

    @Test
    fun `swaps down after half of the row`() {
        assertEquals(1, dragSwapDirection(offsetPx = 51f, rowHeightPx = 100f, canMoveUp = true, canMoveDown = true))
    }

    @Test
    fun `respects missing move direction`() {
        assertEquals(0, dragSwapDirection(offsetPx = -80f, rowHeightPx = 100f, canMoveUp = false, canMoveDown = true))
        assertEquals(0, dragSwapDirection(offsetPx = 80f, rowHeightPx = 100f, canMoveUp = true, canMoveDown = false))
    }

    @Test
    fun `unknown row height never swaps`() {
        assertEquals(0, dragSwapDirection(offsetPx = 100f, rowHeightPx = 0f, canMoveUp = true, canMoveDown = true))
    }
}
