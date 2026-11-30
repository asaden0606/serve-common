package net.funbari.common.db;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.lang.reflect.Proxy;
import java.sql.Array;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

public class SetWrapperTest {

    @Test
    public void gettersReturnTypedValuesAndConvertSqlDates() {
        Map<String, Object> values = new HashMap<>();
        var date = LocalDate.of(2026, 9, 28);
        var timestamp = LocalDateTime.of(2026, 9, 28, 12, 30, 45);
        values.put("date", Date.valueOf(date));
        values.put("timestamp", Timestamp.valueOf(timestamp));
        values.put("boolean", true);
        values.put("string", "value");
        values.put("long", 12L);
        values.put("integer", 34);
        values.put("double", 5.5d);
        values.put("float", 6.5f);

        var wrapper = new SetWrapper(values);

        assertEquals(date, wrapper.getDate("date"));
        assertEquals(timestamp, wrapper.getTimestamp("timestamp"));
        assertEquals(Boolean.TRUE, wrapper.getBoolean("boolean"));
        assertEquals("value", wrapper.getString("string"));
        assertEquals(Long.valueOf(12), wrapper.getLong("long"));
        assertEquals(Integer.valueOf(34), wrapper.getInteger("integer"));
        assertEquals(Double.valueOf(5.5), wrapper.getDouble("double"));
        assertEquals(Float.valueOf(6.5f), wrapper.getFloat("float"));
    }

    @Test
    public void gettersReturnNullForMissingAndNullValues() {
        Map<String, Object> values = new HashMap<>();
        values.put("null", null);
        var wrapper = new SetWrapper(values);

        assertNull(wrapper.getString("missing"));
        assertNull(wrapper.getString("null"));
        assertNull(wrapper.getDate("missing"));
        assertNull(wrapper.getTimestamp("missing"));
        assertNull(wrapper.getIntArray("missing"));
    }

    @Test
    public void gettersReturnNullForUnparseableWrongValueType() {
        var wrapper = new SetWrapper(Map.of("integer", "not an integer"));
        assertNull(wrapper.getInteger("integer"));
    }

    @Test
    public void intArrayGetterConvertsSqlArrayContents() {
        Array sqlArray = (Array) Proxy.newProxyInstance(
                Array.class.getClassLoader(),
                new Class<?>[] { Array.class },
                (proxy, method, args) -> method.getName().equals("getArray")
                        ? new Integer[] { 1, 2, 3 }
                        : null);
        var wrapper = new SetWrapper(Map.of("values", sqlArray));

        assertArrayEquals(new Integer[] { 1, 2, 3 }, wrapper.getIntArray("values"));
    }
}