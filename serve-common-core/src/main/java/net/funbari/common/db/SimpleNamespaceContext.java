package net.funbari.common.db;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;

/**
 * 名前空間設定コンテキスト
 *

 *
 */
public class SimpleNamespaceContext implements NamespaceContext {
    private final HashMap<String, String> prefixToUri = new HashMap<>();
    private final HashMap<String, String> UriToPrefix = new HashMap<>();

    /**
     * マッピング追加メソッド
     *
     * @param inPrefix
     *            修飾子
     * @param inURI
     *            URL
     */
    public void addMapping(String inPrefix, String inURI) {
        prefixToUri.put(inPrefix, inURI);
        UriToPrefix.put(inURI, inPrefix);
    }

    /**
     * コンストラクタ
     */
    public SimpleNamespaceContext() {
        addMapping(XMLConstants.XML_NS_PREFIX, XMLConstants.XML_NS_URI);
        addMapping(XMLConstants.XMLNS_ATTRIBUTE,
                XMLConstants.XMLNS_ATTRIBUTE_NS_URI);
    }

    /**
     * 指定した修飾子からURIの取得するメソッド
     */
    @Override
    public String getNamespaceURI(String inPrefix) {
        if (inPrefix == null) {
            throw new IllegalArgumentException();
        }
        String result = prefixToUri.get(inPrefix);
        // return result != null ? result : XMLConstants.NULL_NS_URI;
        return result;
    }

    /**
     * URIから修飾子の取得メソッド
     */
    @Override
    public String getPrefix(String namespaceURI) {
        if (namespaceURI == null) {
            throw new IllegalArgumentException();
        }

        return UriToPrefix.get(namespaceURI);
    }

    /**
     * URIから修飾子の取得メソッド
     */
    public Iterator<String> getPrefixes(String namespaceURI) {
        String prefix = getPrefix(namespaceURI);
        ArrayList<String> al = new ArrayList<>();
        if (prefix != null) {
            al.add(prefix);
        }

        return al.iterator();
    }
}
