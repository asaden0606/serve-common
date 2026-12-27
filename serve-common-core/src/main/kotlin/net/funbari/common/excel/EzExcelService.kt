package net.funbari.common.excel

import net.funbari.common.constant.CommonErrors
import net.funbari.common.exceptions.BusinessException
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.Closeable
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import java.util.Calendar
import java.util.Date

/**
 * エクセル操作クラス
 */
open class EzExcelService private constructor(
    private var mWorkBook: Workbook?,
    private var mCurrentSheet: Sheet
) : Closeable {

    open val lastRowNum: Int
        get() = mCurrentSheet.lastRowNum

    open val sheetNum: Int
        get() = this.mWorkBook!!.numberOfSheets

    override fun close() {
        mWorkBook?.let { wb ->
            try {
                wb.close()
            } catch (ex: Exception) {
            }
        }
    }

    protected open fun getCell(inPoint: EPoint): Cell {
        return getCell(inPoint.X, inPoint.Y)
    }

    open fun getText(inPoint: EPoint): String? {
        val c = getCell(inPoint.X, inPoint.Y)
        return if (c.cellType == CellType.STRING) {
            c.stringCellValue
        } else {
            null
        }
    }

    open fun getDate(inPoint: EPoint): LocalDate? {
        val c = getCell(inPoint.X, inPoint.Y)
        return if (c.cellType == CellType.NUMERIC) {
            val cal = Calendar.getInstance()
            cal.time = c.dateCellValue
            LocalDate.of(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        } else {
            null
        }
    }

    open fun getNumeric(inPoint: EPoint): Double? {
        val c = getCell(inPoint.X, inPoint.Y)
        return if (c.cellType == CellType.NUMERIC) {
            c.numericCellValue
        } else {
            null
        }
    }

    open fun getFormula(inPoint: EPoint): String? {
        val c = getCell(inPoint.X, inPoint.Y)
        return if (c.cellType == CellType.FORMULA) {
            c.cellFormula
        } else {
            null
        }
    }

    open fun copySheet(inSheetIndex: Int) {
        mCurrentSheet = mWorkBook!!.cloneSheet(inSheetIndex)
    }

    open fun setCurrentSheet(inSheetIndex: Int) {
        mCurrentSheet = mWorkBook!!.getSheetAt(inSheetIndex)
    }

    open fun setCurrentSheet(sheetName: String) {
        mCurrentSheet = mWorkBook!!.getSheet(sheetName)
    }

    open fun changeSheetName(inSheetIndex: Int, inSheetName: String) {
        mWorkBook!!.setSheetName(inSheetIndex, inSheetName)
    }

    protected open fun getCell(x: Int, y: Int): Cell {
        var row = mCurrentSheet.getRow(y)
        if (row == null) {
            row = mCurrentSheet.createRow(y)
        }

        var cell = row.getCell(x)
        if (cell == null) {
            cell = row.createCell(x)
        }
        return cell
    }

    open fun write(inPoint: EPoint, inText: String?) {
        var text = inText
        if (text != null && text.isNotEmpty() && text[0] == '=') {
            text = text.replaceFirst("=".toRegex(), "")
            getCell(inPoint).cellFormula = text
        } else {
            getCell(inPoint).setCellValue(text)
        }

        if (text != null) {
            val length = text.split("\n").dropLastWhile { it.isEmpty() }.size
            val size = (12 * length).toFloat()
            val currentSize = mCurrentSheet.getRow(inPoint.Y).heightInPoints
            val height = Math.max(currentSize, size)
            mCurrentSheet.getRow(inPoint.Y).heightInPoints = height
        }
    }

    open fun write(inPoint: EPoint, inValue: Date) {
        getCell(inPoint).setCellValue(inValue)
    }

    open fun write(inPoint: EPoint, inValue: Double) {
        getCell(inPoint).setCellValue(inValue)
    }

    open fun deleteRow(inY: Int) {
        mCurrentSheet.shiftRows(inY + 1, mCurrentSheet.lastRowNum, -1)
        for (y in inY until mCurrentSheet.lastRowNum - 1) {
            val height = mCurrentSheet.getRow(y + 1).heightInPoints
            mCurrentSheet.getRow(y).heightInPoints = height
        }
    }

    open fun save(inFilePath: String?) {
        if (inFilePath == null) {
            throw IllegalArgumentException("inFilePath must not be null")
        }
        try {
            FileOutputStream(inFilePath).use { file ->
                mWorkBook!!.write(file)
            }
        } catch (ex: FileNotFoundException) {
            throw BusinessException(CommonErrors.FILE_NOT_FOUND, ex)
        } catch (ex: IOException) {
            throw BusinessException(CommonErrors.FILE_WRITE, ex)
        }
    }

    open fun save(inStream: OutputStream?) {
        if (inStream == null) {
            throw IllegalArgumentException("inStream must not be null")
        }
        try {
            mWorkBook!!.write(inStream)
        } catch (ex: IOException) {
            throw BusinessException(CommonErrors.FILE_WRITE, ex)
        }
    }

    open fun writeLine(inBegin: EPoint?, inValues: Array<out Any?>?) {
        if (inBegin == null || inValues == null) {
            return
        }
        for (x in inValues.indices) {
            val value = inValues[x]
            writeSub(inBegin.plus(x, 0), value)
        }
    }

    private fun writeSub(inPoint: EPoint, inValue: Any?) {
        if (inValue == null) {
            write(inPoint, "")
        } else if (inValue is Double) {
            write(inPoint, inValue)
        } else {
            write(inPoint, inValue.toString())
        }
    }

    open fun writeLine(inBegin: EPoint?, inValues: Collection<Any?>?) {
        if (inBegin == null || inValues == null) {
            return
        }
        var x = 0
        for (value in inValues) {
            writeSub(inBegin.plus(x, 0), value)
            x++
        }
    }

    companion object {
        @JvmStatic
        fun create(): EzExcelService {
            val workBook = XSSFWorkbook()
            val sheet = workBook.createSheet()
            return EzExcelService(workBook, sheet)
        }

        @JvmStatic
        fun create(inTemplatePath: String): EzExcelService {
            try {
                FileInputStream(inTemplatePath).use { stream ->
                    val workBook = WorkbookFactory.create(stream)
                    val currentSheet = workBook.getSheetAt(0)
                    return EzExcelService(workBook, currentSheet)
                }
            } catch (ex: FileNotFoundException) {
                throw BusinessException(CommonErrors.FILE_NOT_FOUND, ex)
            } catch (ex: IOException) {
                throw BusinessException(CommonErrors.FILE_WRITE, ex)
            }
        }

        @JvmStatic
        fun read(inInput: InputStream): EzExcelService {
            try {
                val workBook = WorkbookFactory.create(inInput)
                val currentSheet = workBook.getSheetAt(0)
                return EzExcelService(workBook, currentSheet)
            } catch (ex: IOException) {
                throw BusinessException(CommonErrors.FILE_WRITE, ex)
            }
        }
    }
}
