package net.funbari.common.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MathUtilsTest {

    @Test
    fun increaseAndDivideHandleZeroAndNullSafely() {
        assertNull(MathUtils.increase(null, 10f))
        assertNull(MathUtils.increase(10f, 0f))
        assertEquals(0.5f, MathUtils.increase(15f, 10f)!!, 0.0001f)

        assertNull(MathUtils.devide(10f, 0f))
        assertNull(MathUtils.devide(null, 2f))
        assertEquals(5f, MathUtils.devide(10f, 2f)!!, 0.0001f)
    }

    @Test
    fun addMultiplyAndPowersetWork() {
        assertNull(MathUtils.add(null as Int?, 1))
        assertEquals(3, MathUtils.add(1, 2))
        assertNull(MathUtils.multiply(null as Int?, 2))
        assertEquals(6, MathUtils.multiply(2, 3))
        assertEquals(4, MathUtils.powerset(listOf("a", "b")).size)
    }
}
