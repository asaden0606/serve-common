package net.funbari.common.db

import java.sql.Array as SqlArray
import java.sql.Date
import java.sql.SQLException
import java.sql.Timestamp
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * ResultSetのラッパークラス
 */
open class SetWrapper(vals: Map<String, Any?>?) {
    private val vals: Map<String, Any?> = vals ?: emptyMap()

    private fun <T> getValue(columnName: String, type: Class<T>): T? {
        if (!vals.containsKey(columnName)) {
            return null
        }
        return type.cast(vals[columnName])
    }

    /**
     * 時刻取得メソッド
     *
     * @param inColumnName カラム名
     * @return 時刻
     */
    open fun getDate(inColumnName: String): LocalDate? {
        val value = vals[inColumnName] ?: return null
        if (value is LocalDate) {
            return value
        }
        if (value is Date) {
            return value.toLocalDate()
        }
        if (value is Timestamp) {
            return value.toLocalDateTime().toLocalDate()
        }
        if (value is LocalDateTime) {
            return value.toLocalDate()
        }
        return try {
            LocalDate.parse(value.toString())
        } catch (e: Exception) {
            null
        }
    }

    open fun getTimestamp(inColumnName: String): LocalDateTime? {
        val value = vals[inColumnName] ?: return null
        if (value is LocalDateTime) {
            return value
        }
        if (value is Timestamp) {
            return value.toLocalDateTime()
        }
        if (value is Date) {
            return value.toLocalDate().atStartOfDay()
        }
        if (value is LocalDate) {
            return value.atStartOfDay()
        }
        return try {
            LocalDateTime.parse(value.toString())
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 配列取得メソッド
     *
     * @param inColumnName カラム名
     * @return 配列
     */
    @Suppress("UNCHECKED_CAST")
    open fun getIntArray(inColumnName: String): Array<Int?>? {
        val value = vals[inColumnName] ?: return null
        if (value is Array<*>) {
            return value as Array<Int?>
        }
        if (value is SqlArray) {
            return try {
                value.array as Array<Int?>?
            } catch (ex: SQLException) {
                throw RuntimeException(ex)
            }
        }
        return try {
            val arr = getValue(inColumnName, SqlArray::class.java)
            if (arr == null) null else arr.array as Array<Int?>?
        } catch (ex: SQLException) {
            throw RuntimeException(ex)
        }
    }

    /**
     * Boolean取得メソッド
     *
     * @param inColumnName カラム名
     * @return 取得した値
     */
    open fun getBoolean(inColumnName: String): Boolean? {
        val value = vals[inColumnName] ?: return null
        if (value is Boolean) {
            return value
        }
        if (value is Number) {
            return value.toInt() != 0
        }
        return value.toString().toBoolean()
    }

    /**
     * String取得メソッド
     *
     * @param inColumnName カラム名
     * @return 取得した値
     */
    open fun getString(inColumnName: String): String? {
        val value = vals[inColumnName]
        return value?.toString()
    }

    /**
     * Long型で取得するメソッド
     *
     * @param inColumnName カラム名
     * @return 取得した値
     */
    open fun getLong(inColumnName: String): Long? {
        val value = vals[inColumnName] ?: return null
        if (value is Number) {
            return value.toLong()
        }
        return try {
            value.toString().toLong()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Integer型で取得するメソッド
     *
     * @param inColumnName カラム名
     * @return 取得した値
     */
    open fun getInteger(inColumnName: String): Int? {
        val value = vals[inColumnName] ?: return null
        if (value is Number) {
            return value.toInt()
        }
        return try {
            value.toString().toInt()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Double型で取得するメソッド
     *
     * @param inColumnName カラム名
     * @return 取得した値
     */
    open fun getDouble(inColumnName: String): Double? {
        val value = vals[inColumnName] ?: return null
        if (value is Number) {
            return value.toDouble()
        }
        return try {
            value.toString().toDouble()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Float型で取得するメソッド
     *
     * @param inColumnName カラム名
     * @return 取得した値
     */
    open fun getFloat(inColumnName: String): Float? {
        val value = vals[inColumnName] ?: return null
        if (value is Number) {
            return value.toFloat()
        }
        return try {
            value.toString().toFloat()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 終了するメソッド
     */
    open fun close() {
    }
}
