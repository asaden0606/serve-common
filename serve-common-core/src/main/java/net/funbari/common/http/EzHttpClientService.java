package net.funbari.common.http;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.funbari.common.constant.CommonErrors;
import net.funbari.common.exceptions.BusinessException;

/**
 * 簡単にHTTPメソッドを行えるClientクラス
 */
public class EzHttpClientService extends IHttpClientService {
    private static final Logger logger = LogManager.getLogger(EzHttpClientService.class);
    private static final int MAX_TRY_COUNT = 1;
    private static final Map<String, Date> LAST_DATES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> HOST_LOCKS = new ConcurrentHashMap<>();

    private final HashMap<String, String> mHeaders;
    private final CloseableHttpClient mClient;
    private int maxTryCount = EzHttpClientService.MAX_TRY_COUNT;

    public static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    public static final String DEFAULT_ACCEPT = "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8";
    public static final String DEFAULT_ACCEPT_LANGUAGE = "ja,en-US;q=0.7,en;q=0.3";

    public EzHttpClientService() {
        var sslContext = SSLContexts.createDefault();
        var sslsf = new SSLConnectionSocketFactory(sslContext,
                new String[] { "TLSv1.3", "TLSv1.2" },
                null,
                SSLConnectionSocketFactory.getDefaultHostnameVerifier());

        var requestConfig = RequestConfig.custom().setCookieSpec(CookieSpecs.STANDARD).build();

        mClient = HttpClients.custom()
                .setSSLSocketFactory(sslsf)
                .setDefaultRequestConfig(requestConfig)
                .setUserAgent(DEFAULT_USER_AGENT)
                .build();

        mHeaders = new HashMap<>();
    }

    public void setMaxTryCount(int tryCount) {
        this.maxTryCount = tryCount;
    }

    public void addHeader(String inKey, String inValue) {
        mHeaders.put(inKey, inValue);
    }

    public void clearHeader() {
        mHeaders.clear();
    }

    private final static int WAIT_SLEEP_TIME = 1000 * 5;

    static String maskUrl(String inURL) {
        if (inURL == null) {
            return "";
        }
        return inURL.replaceAll("(?i)(apikey|api_key|token)=[^&\\s]+", "$1=***");
    }

    private String getHost(String inURL) {
        if (inURL == null || inURL.isBlank()) {
            throw new BusinessException(CommonErrors.INVALID_DATA, "inURL");
        }
        try {
            var uri = java.net.URI.create(inURL);
            var host = uri.getHost();
            return host != null ? host : "";
        } catch (Exception ex) {
            throw new BusinessException(CommonErrors.INVALID_DATA, ex);
        }
    }

    private void preSleep(String inHost) {
        if (inHost == null || inHost.isBlank()) {
            return;
        }

        Object hostLock = HOST_LOCKS.computeIfAbsent(inHost, k -> new Object());
        synchronized (hostLock) {
            Date oldDate = LAST_DATES.get(inHost);
            if (oldDate != null) {
                long span = 2000 - (System.currentTimeMillis() - oldDate.getTime());
                if (span > 0) {
                    logger.info("スリープ:{}ms ({})", span, inHost);
                    sleep(span);
                }
            }
            LAST_DATES.put(inHost, new Date());
        }
    }

    private void success(String host) {
        if (host != null && !host.isBlank()) {
            LAST_DATES.put(host, new Date());
        }
    }

    private void sleep(long span) {
        try {
            Thread.sleep(span);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            logger.warn("スリープ中に割り込みが発生しました", ex);
        }
    }

    @Override
    public InputStream get(String inURL, String encode) {
        logger.info("GET:" + maskUrl(inURL));
        var host = getHost(inURL);
        preSleep(host);

        Exception lastException = null;
        for (var i = 0; i < maxTryCount; i++) {
            try {
                var result = getRaw(inURL);
                success(host);

                return result;
            } catch (Exception404 ex) {
                throw new BusinessException(CommonErrors.FILE_NOT_FOUND, ex);
            } catch (Exception ex) {
                lastException = ex;
                logger.warn("", ex);
            }

            sleep(WAIT_SLEEP_TIME);
        }

        throw lastException != null
                ? new BusinessException(CommonErrors.GET_OVER_COUNT, lastException, lastException.getMessage())
                : new BusinessException(CommonErrors.GET_OVER_COUNT);
    }

    @Override
    public InputStream getForce(String inURL, String encode) {
        return this.get(inURL, encode);
    }

    @Override
    public InputStream getForce(String inURL) {
        return this.get(inURL);
    }

    private void setHeaders(HttpRequestBase inRequest) {
        if (!mHeaders.containsKey("User-Agent")) {
            inRequest.addHeader("User-Agent", DEFAULT_USER_AGENT);
        }
        if (!mHeaders.containsKey("Accept")) {
            inRequest.addHeader("Accept", DEFAULT_ACCEPT);
        }
        if (!mHeaders.containsKey("Accept-Language")) {
            inRequest.addHeader("Accept-Language", DEFAULT_ACCEPT_LANGUAGE);
        }
        for (var entry : mHeaders.entrySet()) {
            inRequest.addHeader(entry.getKey(), entry.getValue());
        }
    }

    private InputStream getRaw(String inURL) throws Exception {
        HttpGet method = null;
        try {
            method = new HttpGet(inURL);
            setHeaders(method);
            HttpResponse res = mClient.execute(method);

            byte[] bytes = EntityUtils.toByteArray(res.getEntity());
            int status = res.getStatusLine().getStatusCode();
            if (status == 404) {
                throw new Exception404("404エラーが返されました。ループを終了します。Status = " + status + ",URL=" + maskUrl(inURL));
            }

            if (status != 200) {
                throw new Exception("200番以外のコードが返却されました。Status=" + status + ",URL=" + maskUrl(inURL));
            }

            return new java.io.ByteArrayInputStream(bytes);
        } finally {
            if (method != null) {
                method.releaseConnection();
            }
        }
    }

    private InputStream postRaw(String inURL, HashMap<String, String> inParams, String encode) throws Exception {
        HttpPost method = null;
        try {
            method = new HttpPost(inURL);
            setHeaders(method);
            List<NameValuePair> params = new ArrayList<>();
            for (String key : inParams.keySet()) {
                params.add(new BasicNameValuePair(key, inParams.get(key)));
            }
            method.setEntity(new UrlEncodedFormEntity(params, encode));
            HttpResponse res = mClient.execute(method);

            byte[] bytes = EntityUtils.toByteArray(res.getEntity());

            int status = res.getStatusLine().getStatusCode();
            if (status == 404) {
                throw new Exception404("404エラーが返されました。ループを終了します。Status = " + status + ",URL=" + maskUrl(inURL));
            }

            if (status != 200) {
                throw new Exception("200番以外のコードが返却されました。Status=" + status + ",URL=" + maskUrl(inURL));
            }

            return new java.io.ByteArrayInputStream(bytes);
        } finally {
            if (method != null) {
                method.releaseConnection();
            }
        }
    }

    @Override
    public InputStream post(String inURL, HashMap<String, String> inParams, String encode) {
        logger.info("Post:" + maskUrl(inURL));
        var host = getHost(inURL);
        preSleep(host);

        Exception lastException = null;
        for (int i = 0; i < maxTryCount; i++) {
            try {
                var result = postRaw(inURL, inParams, encode);
                success(host);
                return result;
            } catch (Exception404 ex) {
                throw new BusinessException(CommonErrors.FILE_NOT_FOUND, ex);
            } catch (Exception ex) {
                lastException = ex;
                logger.warn("", ex);
            }

            sleep(WAIT_SLEEP_TIME);
        }

        throw lastException != null
                ? new BusinessException(CommonErrors.GET_OVER_COUNT, lastException, lastException.getMessage())
                : new BusinessException(CommonErrors.GET_OVER_COUNT);
    }

    @Override
    public void close() {
        try {
            mClient.close();
        } catch (Exception ex) {
        }
    }
}
