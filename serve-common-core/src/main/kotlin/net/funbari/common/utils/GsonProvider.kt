package net.funbari.common.utils

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

open class GsonProvider {
    companion object {
        // LocalDate用のTypeAdapterを定義
        private val LOCAL_DATE_TYPE_ADAPTER: TypeAdapter<LocalDate> = object : TypeAdapter<LocalDate>() {
            private val formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

            @Throws(IOException::class)
            override fun write(out: JsonWriter, value: LocalDate?) {
                if (value == null) {
                    out.nullValue()
                    return
                }
                out.value(formatter.format(value))
            }

            @Throws(IOException::class)
            override fun read(`in`: JsonReader): LocalDate? {
                if (`in`.peek() == JsonToken.NULL) {
                    `in`.nextNull()
                    return null
                }
                return LocalDate.parse(`in`.nextString(), formatter)
            }
        }

        // LocalDateTime用のTypeAdapterを定義
        private val LOCAL_DATE_TIME_TYPE_ADAPTER: TypeAdapter<LocalDateTime> = object : TypeAdapter<LocalDateTime>() {
            private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

            @Throws(IOException::class)
            override fun write(out: JsonWriter, value: LocalDateTime?) {
                if (value == null) {
                    out.nullValue()
                    return
                }
                out.value(formatter.format(value))
            }

            @Throws(IOException::class)
            override fun read(`in`: JsonReader): LocalDateTime? {
                if (`in`.peek() == JsonToken.NULL) {
                    `in`.nextNull()
                    return null
                }
                return LocalDateTime.parse(`in`.nextString(), formatter)
            }
        }

        // 共通で使える Gson インスタンス
        @JvmField
        val GSON: Gson = GsonBuilder()
            .registerTypeAdapter(LocalDate::class.java, LOCAL_DATE_TYPE_ADAPTER)
            .registerTypeAdapter(LocalDateTime::class.java, LOCAL_DATE_TIME_TYPE_ADAPTER)
            .create()
    }
}
