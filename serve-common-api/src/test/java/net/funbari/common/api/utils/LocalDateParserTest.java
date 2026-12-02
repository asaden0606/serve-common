package net.funbari.common.api.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.junit.Test;

public class LocalDateParserTest {
    @Test
    public void parseTrimmed_acceptsSurroundingWhitespace() {
        assertEquals(LocalDate.of(2026, 11, 30), LocalDateParser.parseTrimmed(" 2026-11-30 "));
    }

    @Test
    public void parseTrimmed_rejectsInvalidDate() {
        assertThrows(DateTimeParseException.class, () -> LocalDateParser.parseTrimmed("2026-02-30"));
    }
}
