package net.funbari.common.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

import net.funbari.common.exceptions.BusinessException;

public class CSVUtilsTest {

    @Test
    public void writerAndReaderRoundTripWorks() throws Exception {
        var out = new ByteArrayOutputStream();
        try (var writer = CSVUtils.writer(out)) {
            writer.writeNext(new String[] { "a", "b,c", "テスト" });
        }
        try (var reader = CSVUtils.reader(new ByteArrayInputStream(out.toByteArray()))) {
            String[] row = reader.readNext();
            assertArrayEquals(new String[] { "a", "b,c", "テスト" }, row);
        }
    }

    @Test
    public void readerWithUtf8AndMissingFileThrowsBusinessException() throws Exception {
        var bytes = "col1,col2\n1,2\n".getBytes(StandardCharsets.UTF_8);
        try (var reader = CSVUtils.reader(new ByteArrayInputStream(bytes), "UTF-8")) {
            assertArrayEquals(new String[] { "col1", "col2" }, reader.readNext());
        }
        assertThrows(BusinessException.class, () -> CSVUtils.reader("non-existent-file-12345.csv"));
    }
}
