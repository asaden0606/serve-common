package net.funbari.common.excel;

import java.io.Closeable;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;

/**
 * エクセル操作クラス
 */
public class EzExcelService implements Closeable {
    private Workbook mWorkBook;
    private Sheet mCurrentSheet;

    private EzExcelService(Workbook book, Sheet sheet) {
        mWorkBook = book;
        mCurrentSheet = sheet;
    }

    public static EzExcelService create() {
        var workBook = new XSSFWorkbook();
        var sheet = workBook.createSheet();
        return new EzExcelService(workBook, sheet);
    }

    public int getLastRowNum() {
        return mCurrentSheet.getLastRowNum();
    }

    public static EzExcelService create(String inTemplatePath) {
        try (var stream = new FileInputStream(inTemplatePath)) {
            var workBook = WorkbookFactory.create(stream);
            var currentSheet = workBook.getSheetAt(0);
            return new EzExcelService(workBook, currentSheet);
        } catch (FileNotFoundException ex) {
            throw new BusinessException(CommonErrors.FILE_NOT_FOUND, ex);
        } catch (IOException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        }
    }

    public static EzExcelService read(InputStream inInput) {
        try {
            var workBook = WorkbookFactory.create(inInput);
            var currentSheet = workBook.getSheetAt(0);
            return new EzExcelService(workBook, currentSheet);
        } catch (IOException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        }
    }

    @Override
    public void close() {
        if (mWorkBook != null) {
            try {
                mWorkBook.close();
            } catch (Exception ex) {
            }
        }
    }

    protected Cell getCell(EPoint inPoint) {
        return getCell(inPoint.X, inPoint.Y);
    }

    public String getText(EPoint inPoint) {
        var c = getCell(inPoint.X, inPoint.Y);
        if (c == null) {
            return null;
        } else if (c.getCellType() == CellType.STRING) {
            return c.getStringCellValue();
        } else {
            return null;
        }
    }

    public int getSheetNum() {
        return this.mWorkBook.getNumberOfSheets();
    }

    public LocalDate getDate(EPoint inPoint) {
        var c = getCell(inPoint.X, inPoint.Y);
        if (c == null) {
            return null;
        } else if (c.getCellType() == CellType.NUMERIC) {
            var cal = Calendar.getInstance();
            cal.setTime(c.getDateCellValue());
            return LocalDate.of(cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH));
        } else {
            return null;
        }
    }

    public Double getNumeric(EPoint inPoint) {
        var c = getCell(inPoint.X, inPoint.Y);
        if (c == null) {
            return null;
        } else if (c.getCellType() == CellType.NUMERIC) {
            return c.getNumericCellValue();
        } else {
            return null;
        }
    }

    public String getFormula(EPoint inPoint) {
        var c = getCell(inPoint.X, inPoint.Y);
        if (c == null) {
            return null;
        } else if (c.getCellType() == CellType.FORMULA) {
            return c.getCellFormula();
        } else {
            return null;
        }
    }

    public void copySheet(int inSheetIndex) {
        mCurrentSheet = mWorkBook.cloneSheet(inSheetIndex);
    }

    public void setCurrentSheet(int inSheetIndex) {
        mCurrentSheet = mWorkBook.getSheetAt(inSheetIndex);
    }

    public void setCurrentSheet(String sheetName) {
        mCurrentSheet = mWorkBook.getSheet(sheetName);
    }

    public void changeSheetName(int inSheetIndex, String inSheetName) {
        mWorkBook.setSheetName(inSheetIndex, inSheetName);
    }

    protected Cell getCell(int x, int y) {
        var row = mCurrentSheet.getRow(y);
        if (row == null) {
            row = mCurrentSheet.createRow(y);
        }

        var cell = row.getCell(x);
        if (cell == null) {
            cell = row.createCell(x);
        }
        return cell;
    }

    public void write(EPoint inPoint, String inText) {
        if (inText != null && !inText.isEmpty() && inText.charAt(0) == '=') {
            inText = inText.replaceFirst("=", "");
            getCell(inPoint).setCellFormula(inText);
        } else {
            getCell(inPoint).setCellValue(inText);
        }

        if (inText != null) {
            var length = (inText.split("\n").length);
            var size = 12 * length;
            var currentSize = mCurrentSheet.getRow(inPoint.Y).getHeightInPoints();
            var height = Math.max(currentSize, size);
            mCurrentSheet.getRow(inPoint.Y).setHeightInPoints(height);
        }
    }

    private void write(EPoint inPoint, Double inValue) {
        getCell(inPoint).setCellValue(inValue);
    }

    public void write(EPoint inPoint, Date inValue) {
        getCell(inPoint).setCellValue(inValue);
    }

    public void write(EPoint inPoint, double inValue) {
        getCell(inPoint).setCellValue(inValue);
    }

    public void deleteRow(int inY) {
        mCurrentSheet.shiftRows(inY + 1, mCurrentSheet.getLastRowNum(), -1);
        for (var y = inY; y < mCurrentSheet.getLastRowNum() - 1; y++) {
            var height = mCurrentSheet.getRow(y + 1).getHeightInPoints();
            mCurrentSheet.getRow(y).setHeightInPoints(height);
        }
    }

    public void save(String inFilePath) {
        if (inFilePath == null) {
            throw new IllegalArgumentException("inFilePath must not be null");
        }
        try (var file = new FileOutputStream(inFilePath)) {
            mWorkBook.write(file);
        } catch (FileNotFoundException ex) {
            throw new BusinessException(CommonErrors.FILE_NOT_FOUND, ex);
        } catch (IOException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        }
    }

    public void save(OutputStream inStream) {
        if (inStream == null) {
            throw new IllegalArgumentException("inStream must not be null");
        }
        try {
            mWorkBook.write(inStream);
        } catch (IOException ex) {
            throw new BusinessException(CommonErrors.FILE_WRITE, ex);
        }
    }

    public void writeLine(EPoint inBegin, Object[] inValues) {
        if (inBegin == null || inValues == null) {
            return;
        }
        for (var x = 0; x < inValues.length; x++) {
            var val = inValues[x];
            writeSub(inBegin.plus(x, 0), val);
        }
    }

    private void writeSub(EPoint inPoint, Object inValue) {
        if (inValue == null) {
            write(inPoint, "");
        } else if (inValue instanceof Double value) {
            write(inPoint, value);
        } else {
            write(inPoint, inValue.toString());
        }
    }

    public void writeLine(EPoint inBegin, Collection<? extends Object> inValues) {
        if (inBegin == null || inValues == null) {
            return;
        }
        var x = 0;
        for (var str : inValues) {
            writeSub(inBegin.plus(x, 0), str);
            x++;
        }
    }
}
