package net.funbari.common.utils

import com.opencsv.CSVReader
import com.opencsv.CSVWriter
import net.funbari.common.constant.CommonErrors
import net.funbari.common.exceptions.BusinessException
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.io.Reader
import java.io.UnsupportedEncodingException

open class CSVUtils {
    companion object {
        /**
         * CSV書き込みクラスを生成するメソッド
         * @param inFilePath 対象ファイル
         * @return CSV書き込みクラス
         */
        @JvmStatic
        fun writer(inFilePath: String): CSVWriter {
            return try {
                val osw = OutputStreamWriter(FileOutputStream(inFilePath), "SJIS")
                CSVWriter(osw)
            } catch (ex: UnsupportedEncodingException) {
                throw BusinessException(CommonErrors.FILE_WRITE, ex)
            } catch (ex: FileNotFoundException) {
                throw BusinessException(CommonErrors.FILE_NOT_FOUND, ex)
            }
        }

        @JvmStatic
        fun writer(stream: OutputStream): CSVWriter {
            return try {
                val osw = OutputStreamWriter(stream, "SJIS")
                CSVWriter(osw)
            } catch (ex: UnsupportedEncodingException) {
                throw BusinessException(CommonErrors.FILE_WRITE, ex)
            }
        }

        /**
         * CSV読み込みクラスを生成するメソッド
         * @param inFilePath 対象ファイル
         * @return CSV読み込みクラス
         */
        @JvmStatic
        fun reader(inFilePath: String): CSVReader {
            return try {
                CSVReader(InputStreamReader(FileInputStream(File(inFilePath)), "SJIS"))
            } catch (ex: FileNotFoundException) {
                throw BusinessException(CommonErrors.FILE_OPEN, ex)
            } catch (ex: UnsupportedEncodingException) {
                throw BusinessException(CommonErrors.FILE_READ, ex)
            }
        }

        @JvmStatic
        fun reader(reader: Reader): CSVReader {
            return CSVReader(reader)
        }

        /**
         * CSV読み込みクラスを生成するメソッド
         * @param inStream 対象ストリーム
         * @return CSV読み込みクラス
         */
        @JvmStatic
        fun reader(inStream: InputStream): CSVReader {
            return try {
                CSVReader(InputStreamReader(inStream, "SJIS"))
            } catch (ex: UnsupportedEncodingException) {
                throw BusinessException(CommonErrors.FILE_READ, ex)
            }
        }

        @JvmStatic
        fun reader(inStream: InputStream, inEncode: String): CSVReader {
            return try {
                CSVReader(InputStreamReader(inStream, inEncode))
            } catch (ex: UnsupportedEncodingException) {
                throw BusinessException(CommonErrors.FILE_READ, ex)
            }
        }
    }
}
