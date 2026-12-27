package net.funbari.common.utils

import net.funbari.common.exceptions.BusinessException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FormatUtilsTest {

    @Test
    fun toHalfCharacter_convertsFullWidthAlphabet() {
        assertEquals("ABCxyz123", FormatUtils.toHalfCharacter("ＡＢＣｘｙｚ123"))
        assertNull(FormatUtils.toHalfCharacter(null))
    }

    @Test
    fun dirty2Long_parsesJapaneseUnits() {
        assertEquals(1_200_000_000L, FormatUtils.dirty2Long("12億"))
        assertEquals(350_000L, FormatUtils.dirty2Long("35万"))
        assertNull(FormatUtils.dirty2Long("---"))
    }

    @Test
    fun toPercentText_and_toRatio() {
        assertEquals("12.3%", FormatUtils.toPercentText(0.123f))
        assertEquals(0.123f, FormatUtils.toRatio("12.3%")!!, 0.0001f)
        assertNull(FormatUtils.toPercentText(null))
    }

    @Test
    fun isWeekday_checksWeekend() {
        assertTrue(FormatUtils.isWeekday(LocalDate.of(2026, 12, 2))) // Wednesday
        assertFalse(FormatUtils.isWeekday(LocalDate.of(2026, 12, 5))) // Saturday
    }

    @Test(expected = BusinessException::class)
    fun check_throwsOnNull() {
        FormatUtils.check(null, "target")
    }
}
