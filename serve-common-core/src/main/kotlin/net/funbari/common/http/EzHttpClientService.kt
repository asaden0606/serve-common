package net.funbari.common.http

import net.funbari.common.constant.CommonErrors
import net.funbari.common.exceptions.BusinessException
import org.apache.http.HttpResponse
import org.apache.http.NameValuePair
import org.apache.http.client.config.CookieSpecs
import org.apache.http.client.config.RequestConfig
import org.apache.http.client.entity.UrlEncodedFormEntity
import org.apache.http.client.methods.HttpGet
import org.apache.http.client.methods.HttpPost
import org.apache.http.client.methods.HttpRequestBase
import org.apache.http.conn.ssl.SSLConnectionSocketFactory
import org.apache.http.impl.client.CloseableHttpClient
import org.apache.http.impl.client.HttpClients
import org.apache.http.message.BasicNameValuePair
import org.apache.http.ssl.SSLContexts
import org.apache.http.util.EntityUtils
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.URI
import java.util.Date
import java.util.concurrent.ConcurrentHashMap

/**
 * 簡単にHTTPメソッドを行えるClientクラス
 */
open class EzHttpClientService : IHttpClientService() {
    private val mHeaders: HashMap<String, String>
    private val mClient: CloseableHttpClient
    private var maxTryCount: Int = MAX_TRY_COUNT

    init {
        val sslContext = SSLContexts.createDefault()
        val sslsf = SSLConnectionSocketFactory(
            sslContext,
            arrayOf("TLSv1.3", "TLSv1.2"),
            null,
            SSLConnectionSocketFactory.getDefaultHostnameVerifier()
        )

        val requestConfig = RequestConfig.custom().setCookieSpec(CookieSpecs.STANDARD).build()

        mClient = HttpClients.custom()
            .setSSLSocketFactory(sslsf)
            .setDefaultRequestConfig(requestConfig)
            .setUserAgent(DEFAULT_USER_AGENT)
            .build()

        mHeaders = HashMap()
    }

    open fun setMaxTryCount(tryCount: Int) {
        this.maxTryCount = tryCount
    }

    open fun addHeader(inKey: String, inValue: String) {
        mHeaders[inKey] = inValue
    }

    open fun clearHeader() {
        mHeaders.clear()
    }

    private fun getHost(inURL: String?): String {
        if (inURL.isNullOrBlank()) {
            throw BusinessException(CommonErrors.INVALID_DATA, "inURL")
        }
        return try {
            val uri = URI.create(inURL)
            uri.host ?: ""
        } catch (ex: Exception) {
            throw BusinessException(CommonErrors.INVALID_DATA, ex)
        }
    }

    private fun preSleep(inHost: String?) {
        if (inHost.isNullOrBlank()) {
            return
        }

        val hostLock = HOST_LOCKS.computeIfAbsent(inHost) { Any() }
        synchronized(hostLock) {
            val oldDate = LAST_DATES[inHost]
            if (oldDate != null) {
                val span = 2000 - (System.currentTimeMillis() - oldDate.time)
                if (span > 0) {
                    logger.info("スリープ:{}ms ({})", span, inHost)
                    sleep(span)
                }
            }
            LAST_DATES[inHost] = Date()
        }
    }

    private fun success(host: String?) {
        if (!host.isNullOrBlank()) {
            LAST_DATES[host] = Date()
        }
    }

    private fun sleep(span: Long) {
        try {
            Thread.sleep(span)
        } catch (ex: InterruptedException) {
            Thread.currentThread().interrupt()
            logger.warn("スリープ中に割り込みが発生しました", ex)
        }
    }

    override fun get(inURL: String, encode: String): InputStream {
        logger.info("GET:" + maskUrl(inURL))
        val host = getHost(inURL)
        preSleep(host)

        var lastException: Exception? = null
        for (i in 0 until maxTryCount) {
            try {
                val result = getRaw(inURL)
                success(host)

                return result
            } catch (ex: Exception404) {
                throw BusinessException(CommonErrors.FILE_NOT_FOUND, ex)
            } catch (ex: Exception) {
                lastException = ex
                logger.warn("", ex)
            }

            sleep(WAIT_SLEEP_TIME.toLong())
        }

        throw if (lastException != null) {
            BusinessException(CommonErrors.GET_OVER_COUNT, lastException, lastException.message)
        } else {
            BusinessException(CommonErrors.GET_OVER_COUNT)
        }
    }

    override fun getForce(inURL: String, encode: String): InputStream {
        return this.get(inURL, encode)
    }

    override fun getForce(inURL: String): InputStream {
        return this.get(inURL)
    }

    private fun setHeaders(inRequest: HttpRequestBase) {
        if (!mHeaders.containsKey("User-Agent")) {
            inRequest.addHeader("User-Agent", DEFAULT_USER_AGENT)
        }
        if (!mHeaders.containsKey("Accept")) {
            inRequest.addHeader("Accept", DEFAULT_ACCEPT)
        }
        if (!mHeaders.containsKey("Accept-Language")) {
            inRequest.addHeader("Accept-Language", DEFAULT_ACCEPT_LANGUAGE)
        }
        for (entry in mHeaders.entries) {
            inRequest.addHeader(entry.key, entry.value)
        }
    }

    @Throws(Exception::class)
    private fun getRaw(inURL: String): InputStream {
        var method: HttpGet? = null
        try {
            method = HttpGet(inURL)
            setHeaders(method)
            val res: HttpResponse = mClient.execute(method)

            val bytes = EntityUtils.toByteArray(res.entity)
            val status = res.statusLine.statusCode
            if (status == 404) {
                throw Exception404("404エラーが返されました。ループを終了します。Status = $status,URL=${maskUrl(inURL)}")
            }

            if (status != 200) {
                throw Exception("200番以外のコードが返却されました。Status=$status,URL=${maskUrl(inURL)}")
            }

            return ByteArrayInputStream(bytes)
        } finally {
            method?.releaseConnection()
        }
    }

    @Throws(Exception::class)
    private fun postRaw(inURL: String, inParams: HashMap<String, String>, encode: String): InputStream {
        var method: HttpPost? = null
        try {
            method = HttpPost(inURL)
            setHeaders(method)
            val params: MutableList<NameValuePair> = ArrayList()
            for (key in inParams.keys) {
                params.add(BasicNameValuePair(key, inParams[key]))
            }
            method.entity = UrlEncodedFormEntity(params, encode)
            val res: HttpResponse = mClient.execute(method)

            val bytes = EntityUtils.toByteArray(res.entity)

            val status = res.statusLine.statusCode
            if (status == 404) {
                throw Exception404("404エラーが返されました。ループを終了します。Status = $status,URL=${maskUrl(inURL)}")
            }

            if (status != 200) {
                throw Exception("200番以外のコードが返却されました。Status=$status,URL=${maskUrl(inURL)}")
            }

            return ByteArrayInputStream(bytes)
        } finally {
            method?.releaseConnection()
        }
    }

    override fun post(inURL: String, inParams: HashMap<String, String>, encode: String): InputStream {
        logger.info("Post:" + maskUrl(inURL))
        val host = getHost(inURL)
        preSleep(host)

        var lastException: Exception? = null
        for (i in 0 until maxTryCount) {
            try {
                val result = postRaw(inURL, inParams, encode)
                success(host)
                return result
            } catch (ex: Exception404) {
                throw BusinessException(CommonErrors.FILE_NOT_FOUND, ex)
            } catch (ex: Exception) {
                lastException = ex
                logger.warn("", ex)
            }

            sleep(WAIT_SLEEP_TIME.toLong())
        }

        throw if (lastException != null) {
            BusinessException(CommonErrors.GET_OVER_COUNT, lastException, lastException.message)
        } else {
            BusinessException(CommonErrors.GET_OVER_COUNT)
        }
    }

    override fun close() {
        try {
            mClient.close()
        } catch (ex: Exception) {
        }
    }

    companion object {
        private val logger: Logger = LogManager.getLogger(EzHttpClientService::class.java)
        private const val MAX_TRY_COUNT = 1
        private val LAST_DATES: MutableMap<String, Date> = ConcurrentHashMap()
        private val HOST_LOCKS: ConcurrentHashMap<String, Any> = ConcurrentHashMap()
        private const val WAIT_SLEEP_TIME = 1000 * 5

        const val DEFAULT_USER_AGENT: String =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        const val DEFAULT_ACCEPT: String =
            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8"
        const val DEFAULT_ACCEPT_LANGUAGE: String = "ja,en-US;q=0.7,en;q=0.3"

        @JvmStatic
        fun maskUrl(inURL: String?): String {
            if (inURL == null) {
                return ""
            }
            return inURL.replace(Regex("(?i)(apikey|api_key|token)=[^&\\s]+"), "\$1=***")
        }
    }
}
