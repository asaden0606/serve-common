package net.funbari.common.utils;

import static org.junit.Assert.*;

import java.time.LocalDate;

import org.junit.Test;

import net.funbari.common.exceptions.BusinessException;

public class FormatUtilsTest {

    @Test
    public void toHalfCharacter_convertsFullWidthAlphabet() {
        assertEquals("ABCxyz123", FormatUtils.toHalfCharacter("ＡＢＣｘｙｚ123"));
        assertNull(FormatUtils.toHalfCharacter(null));
    }

    @Test
    public void dutty2Long_parsesJapaneseUnits() {
        assertEquals(Long.valueOf(1_200_000_000L), FormatUtils.dutty2Long("12億"));
        assertEquals(Long.valueOf(350_000L), FormatUtils.dutty2Long("35万"));
        assertNull(FormatUtils.dutty2Long("---"));
    }

    @Test
    public void toPercentText_and_toRatio() {
        assertEquals("12.3%", FormatUtils.toPercentText(0.123f));
        assertEquals(0.123f, FormatUtils.toRatio("12.3%"), 0.0001f);
        assertNull(FormatUtils.toPercentText(null));
    }

    @Test
    public void isWeekday_checksWeekend() {
        assertTrue(FormatUtils.isWeekday(LocalDate.of(2026, 12, 2))); // Wednesday
        assertFalse(FormatUtils.isWeekday(LocalDate.of(2026, 12, 5))); // Saturday
    }

    @Test(expected = BusinessException.class)
    public void check_throwsOnNull() {
        FormatUtils.check(null, "target");
    }
}
