package net.funbari.common.db

import javax.xml.XMLConstants
import javax.xml.namespace.NamespaceContext

/**
 * 名前空間設定コンテキスト
 */
open class SimpleNamespaceContext : NamespaceContext {
    private val prefixToUri = HashMap<String, String>()
    private val uriToPrefix = HashMap<String, String>()

    init {
        addMapping(XMLConstants.XML_NS_PREFIX, XMLConstants.XML_NS_URI)
        addMapping(
            XMLConstants.XMLNS_ATTRIBUTE,
            XMLConstants.XMLNS_ATTRIBUTE_NS_URI
        )
    }

    /**
     * マッピング追加メソッド
     *
     * @param inPrefix 修飾子
     * @param inURI URL
     */
    open fun addMapping(inPrefix: String, inURI: String) {
        prefixToUri[inPrefix] = inURI
        uriToPrefix[inURI] = inPrefix
    }

    /**
     * 指定した修飾子からURIの取得するメソッド
     */
    override fun getNamespaceURI(inPrefix: String?): String? {
        if (inPrefix == null) {
            throw IllegalArgumentException()
        }
        return prefixToUri[inPrefix]
    }

    /**
     * URIから修飾子の取得メソッド
     */
    override fun getPrefix(namespaceURI: String?): String? {
        if (namespaceURI == null) {
            throw IllegalArgumentException()
        }

        return uriToPrefix[namespaceURI]
    }

    /**
     * URIから修飾子の取得メソッド
     */
    override fun getPrefixes(namespaceURI: String?): Iterator<String> {
        val prefix = getPrefix(namespaceURI)
        val al = ArrayList<String>()
        if (prefix != null) {
            al.add(prefix)
        }

        return al.iterator()
    }
}
