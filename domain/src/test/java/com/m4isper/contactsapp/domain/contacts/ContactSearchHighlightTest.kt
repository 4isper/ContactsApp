package com.m4isper.contactsapp.domain.contacts

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ContactSearchHighlightTest {
    @Test
    fun `text match is case insensitive and points at the visible substring`() {
        assertEquals(listOf(8..11), textMatchRanges("Валерия Смирнова", "смир"))
    }

    @Test
    fun `every occurrence is highlighted`() {
        assertEquals(listOf(0..3, 5..8), textMatchRanges("Анна Анна", "анна"))
    }

    @Test
    fun `family first display highlights the family part`() {
        assertEquals(listOf(0..5), textMatchRanges("Петров Иван", "петров"))
    }

    @Test
    fun `query that is blank or longer than the text yields nothing`() {
        assertEquals(emptyList<IntRange>(), textMatchRanges("Иван", "  "))
        assertEquals(emptyList<IntRange>(), textMatchRanges("Иван", "Иванов"))
        assertEquals(emptyList<IntRange>(), textMatchRanges("", "иван"))
    }

    @Test
    fun `digits match maps back to the formatted number`() {
        assertEquals(listOf(4..9), digitMatchRanges("+7 (921) 000-00-03", "9210"))
    }

    @Test
    fun `digits match ignores formatting in the query`() {
        assertEquals(listOf(4..9), digitMatchRanges("+7 (921) 000-00-03", "9-21 (0"))
    }

    @Test
    fun `digits that are not in the number yield nothing`() {
        assertEquals(emptyList<IntRange>(), digitMatchRanges("+7 (921) 000-00-03", "555"))
        assertEquals(emptyList<IntRange>(), digitMatchRanges("+7 (921) 000-00-03", "abc"))
    }
}
