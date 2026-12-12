package net.funbari.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.List;

import org.junit.Test;

public class MathUtilsTest {

    @Test
    public void increaseAndDivideHandleZeroAndNullSafely() {
        assertNull(MathUtils.increase(null, 10f));
        assertNull(MathUtils.increase(10f, 0f));
        assertEquals(0.5f, MathUtils.increase(15f, 10f), 0.0001f);

        assertNull(MathUtils.devide(10f, 0f));
        assertNull(MathUtils.devide(null, 2f));
        assertEquals(5f, MathUtils.devide(10f, 2f), 0.0001f);
    }

    @Test
    public void addMultiplyAndPowersetWork() {
        assertNull(MathUtils.add((Integer) null, 1));
        assertEquals(Integer.valueOf(3), MathUtils.add(1, 2));
        assertNull(MathUtils.multiply((Integer) null, 2));
        assertEquals(Integer.valueOf(6), MathUtils.multiply(2, 3));
        assertEquals(4, MathUtils.powerset(List.of("a", "b")).size());
    }
}
