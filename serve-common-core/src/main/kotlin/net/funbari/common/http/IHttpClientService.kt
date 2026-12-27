package net.funbari.common.http

import java.io.Closeable
import java.io.InputStream

/**
 * HTTPクライアントのインターフェース
 */
abstract class IHttpClientService : Closeable {
    abstract fun get(inURL: String, encode: String): InputStream

    abstract fun getForce(inURL: String, encode: String): InputStream

    abstract fun getForce(inURL: String): InputStream

    open fun get(inURL: String): InputStream {
        return this.get(inURL, "UTF-8")
    }

    abstract fun post(inURL: String, inParameters: HashMap<String, String>, encode: String): InputStream

    open fun post(inURL: String, inParameters: HashMap<String, String>): InputStream {
        return this.post(inURL, inParameters, "UTF-8")
    }
}
