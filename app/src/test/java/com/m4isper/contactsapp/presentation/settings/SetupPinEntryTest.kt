package com.m4isper.contactsapp.presentation.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Два шага установки PIN: первый — выбор кода (длину определяет пользователь,
 * поэтому отправка по клавише), второй — повтор, который сверяется сам, как
 * только набрана длина первого кода.
 */
class SetupPinEntryTest {
    @Test
    fun `a short first entry stays on the first step and flags the hint`() {
        val entry = SetupPinEntry()
        repeat(3) { entry.append(1) }

        assertFalse(entry.confirmFirst())

        assertEquals(SetupStage.FIRST, entry.stage)
        assertTrue(entry.shortFlash)
    }

    @Test
    fun `typing clears the short hint`() {
        val entry = SetupPinEntry()
        repeat(3) { entry.append(1) }
        entry.confirmFirst()

        entry.append(1)

        assertFalse(entry.shortFlash)
    }

    @Test
    fun `confirm first moves to the repeat step with a clean entry`() {
        val entry = SetupPinEntry()
        repeat(4) { entry.append(2) }

        assertTrue(entry.confirmFirst())

        assertEquals(SetupStage.REPEAT, entry.stage)
        assertEquals("2222", entry.first)
        assertEquals("", entry.pin)
        assertFalse(entry.shortFlash)
    }

    @Test
    fun `a partial repeat neither asks to check nor mismatches`() {
        val entry = SetupPinEntry()
        repeat(6) { entry.append(7) }
        entry.confirmFirst()

        assertFalse(entry.append(7))

        assertFalse(entry.mismatch)
        assertFalse(entry.done)
    }

    @Test
    fun `the last repeat digit asks to check`() {
        val entry = SetupPinEntry()
        repeat(4) { entry.append(1) }
        entry.confirmFirst()

        assertFalse(entry.append(1))
        assertFalse(entry.append(1))
        assertFalse(entry.append(1))
        assertTrue(entry.append(1))
    }

    @Test
    fun `a matching repeat confirms and keeps the first code`() {
        val entry = SetupPinEntry()
        repeat(4) { entry.append(1) }
        entry.confirmFirst()
        repeat(3) { entry.append(1) }
        entry.append(1)

        assertTrue(entry.done)
        assertTrue(entry.confirmPair())
        assertFalse(entry.mismatch)
        assertEquals("1111", entry.first)
    }

    @Test
    fun `a differing repeat flags a mismatch and clears the entry`() {
        val entry = SetupPinEntry()
        repeat(4) { entry.append(1) }
        entry.confirmFirst()
        entry.append(1)
        entry.append(1)
        entry.append(1)
        entry.append(5)

        assertFalse(entry.done)
        assertFalse(entry.confirmPair())
        assertTrue(entry.mismatch)
        assertEquals("", entry.pin)
    }

    @Test
    fun `typing after a mismatch clears the error`() {
        val entry = SetupPinEntry()
        repeat(4) { entry.append(1) }
        entry.confirmFirst()
        repeat(3) { entry.append(1) }
        entry.append(5)
        entry.confirmPair()

        entry.append(1)

        assertFalse(entry.mismatch)
    }

    @Test
    fun `delete removes the last digit and clears the mismatch`() {
        val entry = SetupPinEntry()
        repeat(4) { entry.append(1) }
        entry.confirmFirst()
        repeat(3) { entry.append(1) }
        entry.append(9)
        entry.confirmPair()

        entry.append(1)
        entry.append(2)
        entry.delete()

        assertFalse(entry.mismatch)
        assertEquals("1", entry.pin)
    }

    @Test
    fun `the entry caps at the maximum length`() {
        val entry = SetupPinEntry()
        repeat(12) { index -> entry.append(index % 10) }

        assertEquals(MAX_PIN_LENGTH, entry.pin.length)
    }
}
