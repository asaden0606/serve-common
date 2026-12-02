package net.funbari.common.http;

import java.io.Closeable;
import java.io.InputStream;
import java.util.HashMap;

/**
 * HTTPクライアントのインターフェース
 */
public abstract class IHttpClientService implements Closeable {
    public abstract InputStream get(String inURL, String encode);

    public abstract InputStream getForce(String inURL, String encode);

    public abstract InputStream getForce(String inURL);

    public InputStream get(String inURL) {
        return this.get(inURL, "UTF-8");
    }

    public abstract InputStream post(String inURL, HashMap<String, String> inParameters, String encode);

    public InputStream post(String inURL, HashMap<String, String> inParameters) {
        return this.post(inURL, inParameters, "UTF-8");
    }
}
