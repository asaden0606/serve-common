package net.funbari.common.db

import net.funbari.common.constant.CommonErrors
import net.funbari.common.exceptions.BusinessException
import nu.validator.htmlparser.dom.HtmlDocumentBuilder
import org.w3c.dom.Document
import org.w3c.dom.NodeList
import org.xml.sax.InputSource
import java.io.FileNotFoundException
import java.io.FileReader
import java.io.InputStream
import java.io.InputStreamReader
import java.io.Reader
import java.io.UnsupportedEncodingException
import java.nio.charset.StandardCharsets
import javax.xml.xpath.XPath
import javax.xml.xpath.XPathConstants
import javax.xml.xpath.XPathExpressionException
import javax.xml.xpath.XPathFactory

/**
 * HTMLからXPATHにてデータ取得するクラス
 */
open class HTMLPath protected constructor(inReader: Reader) {
    private val mXPath: XPath
    private val mDoc: Document

    init {
        try {
            val xpathFac = XPathFactory.newInstance()
            mXPath = xpathFac.newXPath()

            val builder = HtmlDocumentBuilder()

            mDoc = builder.parse(InputSource(inReader))

            val context = SimpleNamespaceContext()
            context.addMapping("x", "http://www.w3.org/1999/xhtml")

            mXPath.namespaceContext = context
        } catch (ex: Throwable) {
            throw BusinessException(CommonErrors.FILE_OPEN, ex)
        } finally {
            try {
                inReader.close()
            } catch (ignored: Exception) {
            }
        }
    }

    /**
     * XPathにてデータ取得するメソッド
     *
     * @param inPath XPath
     * @return 取得したデータ
     */
    open fun node(inPath: String): String? {
        val result = nodes(inPath)
        if (result.isEmpty()) {
            return null
        }

        return result[0]
    }

    /**
     * 複数の値でXPathの読み込みメソッド
     *
     * @param inPath XPath
     * @return XPathにて読み込まれたデータ
     */
    open fun nodes(inPath: String): List<String> {
        try {
            val list = mXPath.evaluate(
                inPath,
                mDoc,
                XPathConstants.NODESET
            ) as NodeList

            val result = ArrayList<String>()
            for (i in 0 until list.length) {
                result.add(list.item(i).textContent)
            }

            return result
        } catch (ex: XPathExpressionException) {
            throw BusinessException(CommonErrors.FILE_READ, ex)
        }
    }

    companion object {
        @JvmStatic
        fun ofFile(inFile: String): HTMLPath {
            try {
                return ofReader(FileReader(inFile))
            } catch (ex: FileNotFoundException) {
                throw BusinessException(CommonErrors.FILE_NOT_FOUND)
            }
        }

        @JvmStatic
        fun ofStream(inStream: InputStream): HTMLPath {
            return ofReader(InputStreamReader(inStream, StandardCharsets.UTF_8))
        }

        @JvmStatic
        fun ofStream(inStream: InputStream, encoding: String): HTMLPath {
            try {
                return ofReader(InputStreamReader(inStream, encoding))
            } catch (ex: UnsupportedEncodingException) {
                throw BusinessException(CommonErrors.FILE_OPEN, ex)
            }
        }

        @JvmStatic
        fun ofReader(inReader: Reader): HTMLPath {
            return HTMLPath(inReader)
        }
    }
}
