package net.funbari.common.utils;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

/**
 * クラスパス上の設定 JSON リソースを UTF-8 で読み込む共通ヘルパー。
 */
public final class JsonResourceLoader {

    private JsonResourceLoader() {
    }

    /**
     * クラスパス上の JSON ファイルを指定型として読み込む。
     */
    public static <T> T load(String resourcePath, Class<T> type) {
        return load(resourcePath, (Type) type);
    }

    /**
     * クラスパス上の JSON ファイルを指定 Type（ジェネリクス等）として読み込む。
     */
    public static <T> T load(String resourcePath, Type type) {
        try (var stream = JsonResourceLoader.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Missing resource: " + resourcePath);
            }
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                T parsed = GsonProvider.GSON.fromJson(reader, type);
                if (parsed == null) {
                    throw new IllegalStateException("Failed to parse resource: " + resourcePath);
                }
                return parsed;
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load " + resourcePath, e);
        }
    }
}
