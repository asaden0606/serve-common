package net.funbari.common.utils

import java.io.InputStreamReader
import java.lang.reflect.Type
import java.nio.charset.StandardCharsets

/**
 * クラスパス上の設定 JSON リソースを UTF-8 で読み込む共通ヘルパー。
 */
class JsonResourceLoader private constructor() {
    companion object {
        /**
         * クラスパス上の JSON ファイルを指定型として読み込む。
         */
        @JvmStatic
        fun <T> load(resourcePath: String, type: Class<T>): T {
            return load(resourcePath, type as Type)
        }

        /**
         * クラスパス上の JSON ファイルを指定 Type（ジェネリクス等）として読み込む。
         */
        @JvmStatic
        fun <T> load(resourcePath: String, type: Type): T {
            try {
                val stream = JsonResourceLoader::class.java.getResourceAsStream(resourcePath)
                    ?: throw IllegalStateException("Missing resource: $resourcePath")
                stream.use { input ->
                    InputStreamReader(input, StandardCharsets.UTF_8).use { reader ->
                        val parsed: T = GsonProvider.GSON.fromJson(reader, type)
                            ?: throw IllegalStateException("Failed to parse resource: $resourcePath")
                        return parsed
                    }
                }
            } catch (e: IllegalStateException) {
                throw e
            } catch (e: Exception) {
                throw IllegalStateException("Failed to load $resourcePath", e)
            }
        }
    }
}
