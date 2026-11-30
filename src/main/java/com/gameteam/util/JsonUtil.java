package com.gameteam.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Gson 工具：统一 LocalDateTime 的 JSON 格式为 yyyy-MM-dd HH:mm:ss。
 */
public final class JsonUtil {

    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 同时处理序列化与反序列化的时间适配器 */
    private static final TypeAdapter<LocalDateTime> DATE_ADAPTER = new TypeAdapter<LocalDateTime>() {
        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.format(FMT));
            }
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return parseDateTime(in.nextString());
        }
    };

    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, DATE_ADAPTER)
            .create();

    private JsonUtil() {
    }

    /**
     * 兼容 "yyyy-MM-dd HH:mm:ss"、"yyyy-MM-ddTHH:mm"、"yyyy-MM-ddTHH:mm:ss" 等写法。
     */
    public static LocalDateTime parseDateTime(String s) {
        if (s == null) {
            return null;
        }
        s = s.trim();
        if (s.isEmpty()) {
            return null;
        }
        s = s.replace('T', ' ');
        if (s.length() == 16) {
            s = s + ":00";
        } else if (s.length() == 10) {
            s = s + " 00:00:00";
        }
        return LocalDateTime.parse(s, FMT);
    }
}
