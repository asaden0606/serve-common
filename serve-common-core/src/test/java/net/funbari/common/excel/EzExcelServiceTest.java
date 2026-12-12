package net.funbari.common.excel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.junit.Test;

public class EzExcelServiceTest {

    @Test
    public void createWriteSaveAndReadRoundTripWorks() {
        var out = new ByteArrayOutputStream();
        try (var excel = EzExcelService.create()) {
            excel.write(new EPoint(0, 0), "Header");
            excel.write(new EPoint(0, 1), "Hello");
            excel.write(new EPoint(1, 1), 123.0);
            excel.save(out);
        }

        byte[] bytes = out.toByteArray();
        assertTrue(bytes.length > 0);

        try (var readExcel = EzExcelService.read(new ByteArrayInputStream(bytes))) {
            assertEquals("Header", readExcel.getText(new EPoint(0, 0)));
            assertEquals("Hello", readExcel.getText(new EPoint(0, 1)));
            assertEquals(Double.valueOf(123.0), readExcel.getNumeric(new EPoint(1, 1)));
        }
    }
}
