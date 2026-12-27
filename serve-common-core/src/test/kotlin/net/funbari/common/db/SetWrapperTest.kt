package net.funbari.common.db

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.lang.reflect.Proxy
import java.sql.Array as SqlArray
import java.sql.Date
import java.sql.Timestamp
import java.time.LocalDate
import java.time.LocalDateTime

class SetWrapperTest {

    @Test
    fun gettersReturnTypedValuesAndConvertSqlDates() {
        val values = HashMap<String, Any?>()
        val date = LocalDate.of(2026, 9, 28)
        val timestamp = LocalDateTime.of(2026, 9, 28, 12, 30, 45)
        values["date"] = Date.valueOf(date)
        values["timestamp"] = Timestamp.valueOf(timestamp)
        values["boolean"] = true
        values["string"] = "value"
        values["long"] = 12L
        values["integer"] = 34
        values["double"] = 5.5
        values["float"] = 6.5f

        val wrapper = SetWrapper(values)

        assertEquals(date, wrapper.getDate("date"))
        assertEquals(timestamp, wrapper.getTimestamp("timestamp"))
        assertEquals(true, wrapper.getBoolean("boolean"))
        assertEquals("value", wrapper.getString("string"))
        assertEquals(12L, wrapper.getLong("long"))
        assertEquals(34, wrapper.getInteger("integer"))
        assertEquals(5.5, wrapper.getDouble("double"))
        assertEquals(6.5f, wrapper.getFloat("float"))
    }

    @Test
    fun gettersReturnNullForMissingAndNullValues() {
        val values = HashMap<String, Any?>()
        values["null"] = null
        val wrapper = SetWrapper(values)

        assertNull(wrapper.getString("missing"))
        assertNull(wrapper.getString("null"))
        assertNull(wrapper.getDate("missing"))
        assertNull(wrapper.getTimestamp("missing"))
        assertNull(wrapper.getIntArray("missing"))
    }

    @Test
    fun gettersReturnNullForUnparseableWrongValueType() {
        val wrapper = SetWrapper(mapOf("integer" to "not an integer"))
        assertNull(wrapper.getInteger("integer"))
    }

    @Test
    fun intArrayGetterConvertsSqlArrayContents() {
        val sqlArray = Proxy.newProxyInstance(
            SqlArray::class.java.classLoader,
            arrayOf(SqlArray::class.java)
        ) { _, method, _ ->
            if (method.name == "getArray") arrayOf<Int?>(1, 2, 3) else null
        } as SqlArray
        val wrapper = SetWrapper(mapOf("values" to sqlArray))

        assertArrayEquals(arrayOf<Int?>(1, 2, 3), wrapper.getIntArray("values"))
    }
}
