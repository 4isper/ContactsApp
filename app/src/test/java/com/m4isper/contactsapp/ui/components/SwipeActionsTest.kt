package com.m4isper.contactsapp.ui.components

import com.m4isper.contactsapp.domain.model.settings.SwipeAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Свайп срабатывает только там, где выбранное действие есть чем выполнить. */
class SwipeActionsTest {
    @Test
    fun `a call needs a phone`() {
        assertEquals(
            SwipeAction.CALL,
            SwipeAction.CALL.availableWith(canCall = true, canSms = false, canEmail = false),
        )
        assertEquals(
            SwipeAction.NONE,
            SwipeAction.CALL.availableWith(canCall = false, canSms = true, canEmail = true),
        )
    }

    @Test
    fun `sms needs a phone`() {
        assertEquals(
            SwipeAction.SMS,
            SwipeAction.SMS.availableWith(canCall = false, canSms = true, canEmail = false),
        )
        assertEquals(
            SwipeAction.NONE,
            SwipeAction.SMS.availableWith(canCall = true, canSms = false, canEmail = true),
        )
    }

    @Test
    fun `email needs an address`() {
        assertEquals(
            SwipeAction.EMAIL,
            SwipeAction.EMAIL.availableWith(canCall = false, canSms = false, canEmail = true),
        )
        assertEquals(
            SwipeAction.NONE,
            SwipeAction.EMAIL.availableWith(canCall = true, canSms = true, canEmail = false),
        )
    }

    @Test
    fun `no action disables the edge even for a complete contact`() {
        assertEquals(
            SwipeAction.NONE,
            SwipeAction.NONE.availableWith(canCall = true, canSms = true, canEmail = true),
        )
    }

    @Test
    fun `the defaults keep sms on the start edge and the call on the end edge`() {
        val swipe = SwipeActions()

        assertEquals(SwipeAction.SMS, swipe.start)
        assertEquals(SwipeAction.CALL, swipe.end)
    }

    @Test
    fun `in ltr the start edge is reached by swiping right`() {
        val sides = SwipeActions(start = SwipeAction.SMS, end = SwipeAction.CALL).sides(rtl = false)

        assertEquals(SwipeAction.CALL, sides.left)
        assertEquals(SwipeAction.SMS, sides.right)
        assertTrue(sides.rightIsStart)
    }

    @Test
    fun `in rtl the edges are mirrored`() {
        val sides = SwipeActions(start = SwipeAction.SMS, end = SwipeAction.CALL).sides(rtl = true)

        assertEquals(SwipeAction.SMS, sides.left)
        assertEquals(SwipeAction.CALL, sides.right)
        assertFalse(sides.rightIsStart)
    }
}
