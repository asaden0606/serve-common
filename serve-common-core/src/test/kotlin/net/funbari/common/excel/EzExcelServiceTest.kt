package net.funbari.common.excel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class EzExcelServiceTest {

    @Test
    fun createWriteSaveAndReadRoundTripWorks() {
        val out = ByteArrayOutputStream()
        EzExcelService.create().use { excel ->
            excel.write(EPoint(0, 0), "Header")
            excel.write(EPoint(0, 1), "Hello")
            excel.write(EPoint(1, 1), 123.0)
            excel.save(out)
        }

        val bytes = out.toByteArray()
        assertTrue(bytes.isNotEmpty())

        EzExcelService.read(ByteArrayInputStream(bytes)).use { readExcel ->
            assertEquals("Header", readExcel.getText(EPoint(0, 0)))
            assertEquals("Hello", readExcel.getText(EPoint(0, 1)))
            assertEquals(123.0, readExcel.getNumeric(EPoint(1, 1)))
        }
    }
}
