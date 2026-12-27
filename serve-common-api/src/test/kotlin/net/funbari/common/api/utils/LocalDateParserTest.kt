package net.funbari.common.api.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeParseException

class LocalDateParserTest {
    @Test
    fun parseTrimmed_acceptsSurroundingWhitespace() {
        assertEquals(LocalDate.of(2026, 11, 30), LocalDateParser.parseTrimmed(" 2026-11-30 "))
    }

    @Test
    fun parseTrimmed_rejectsInvalidDate() {
        assertThrows(DateTimeParseException::class.java) { LocalDateParser.parseTrimmed("2026-02-30") }
    }
}
