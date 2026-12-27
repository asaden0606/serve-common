package net.funbari.common.utils

import net.funbari.common.exceptions.BusinessException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

class CSVUtilsTest {

    @Test
    @Throws(Exception::class)
    fun writerAndReaderRoundTripWorks() {
        val out = ByteArrayOutputStream()
        CSVUtils.writer(out).use { writer ->
            writer.writeNext(arrayOf("a", "b,c", "テスト"))
        }
        CSVUtils.reader(ByteArrayInputStream(out.toByteArray())).use { reader ->
            val row = reader.readNext()
            assertArrayEquals(arrayOf("a", "b,c", "テスト"), row)
        }
    }

    @Test
    @Throws(Exception::class)
    fun readerWithUtf8AndMissingFileThrowsBusinessException() {
        val bytes = "col1,col2\n1,2\n".toByteArray(StandardCharsets.UTF_8)
        CSVUtils.reader(ByteArrayInputStream(bytes), "UTF-8").use { reader ->
            assertArrayEquals(arrayOf("col1", "col2"), reader.readNext())
        }
        assertThrows(BusinessException::class.java) { CSVUtils.reader("non-existent-file-12345.csv") }
    }
}
