package net.funbari.common.db;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;
import nu.validator.htmlparser.dom.HtmlDocumentBuilder;

/**
 * HTMLからXPATHにてデータ取得するクラス
 */
public class HTMLPath {
	private final XPath mXPath;
	private final Document mDoc;

	public static HTMLPath ofFile(String inFile) {
		try {
			return HTMLPath.ofReader(new FileReader(inFile));
		} catch (FileNotFoundException ex) {
			throw new BusinessException(CommonErrors.FILE_NOT_FOUND);
		}
	}

	public static HTMLPath ofStream(InputStream inStream) {
		return HTMLPath.ofReader(new InputStreamReader(inStream, StandardCharsets.UTF_8));
	}

	public static HTMLPath ofStream(InputStream inStream, String encoding) {
		try {
			return HTMLPath.ofReader(new InputStreamReader(inStream, encoding));
		} catch (UnsupportedEncodingException ex) {
			throw new BusinessException(CommonErrors.FILE_OPEN, ex);
		}
	}

	public static HTMLPath ofReader(Reader inReader) {
		return new HTMLPath(inReader);
	}

	protected HTMLPath(Reader inReader) {
		try {
			var xpathFac = XPathFactory.newInstance();
			mXPath = xpathFac.newXPath();

			var builder = new HtmlDocumentBuilder();

			mDoc = builder.parse(new InputSource(inReader));

			var context = new SimpleNamespaceContext();
			context.addMapping("x", "http://www.w3.org/1999/xhtml");

			mXPath.setNamespaceContext(context);
		} catch (Throwable ex) {
			throw new BusinessException(CommonErrors.FILE_OPEN, ex);
		} finally {
			try {
				inReader.close();
			} catch (Exception ignored) {
			}
		}
	}

	/**
	 * XPathにてデータ取得するメソッド
	 *
	 * @param inPath XPath
	 * @return 取得したデータ
	 */
	public String node(String inPath) {
		List<String> result = nodes(inPath);
		if (result.isEmpty()) {
			return null;
		}

		return result.get(0);
	}

	/**
	 * 複数の値でXPathの読み込みメソッド
	 *
	 * @param inPath XPath
	 * @return XPathにて読み込まれたデータ
	 */
	public List<String> nodes(String inPath) {
		try {
			NodeList list = (NodeList) mXPath.evaluate(
					inPath,
					mDoc,
					XPathConstants.NODESET);

			List<String> result = new ArrayList<>();
			for (int i = 0; i < list.getLength(); i++) {
				result.add(list.item(i).getTextContent());
			}

			return result;
		} catch (XPathExpressionException ex) {
			throw new BusinessException(CommonErrors.FILE_READ, ex);
		}
	}
}
