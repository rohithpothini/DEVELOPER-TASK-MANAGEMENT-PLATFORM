package com.devtask.util;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;

/**
 * Minimal JSON writer used by the controller layer.
 *
 * This project intentionally avoids pulling in Jackson/Gson so the whole
 * backend can run with zero external dependencies besides the MySQL JDBC
 * driver - this keeps the "production-style but beginner-friendly" goal
 * intact and makes the build trivially easy to explain.
 *
 * It supports exactly the types this project needs: Maps, Lists/Collections,
 * Strings, numbers, booleans, null, enums, and our model objects via
 * reflection-free explicit toMap() conversion done in the controllers.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    @SuppressWarnings("unchecked")
    public static String toJson(Object value) {
        StringBuilder sb = new StringBuilder();
        write(value, sb);
        return sb.toString();
    }

    private static void write(Object value, StringBuilder sb) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            writeString(s, sb);
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Enum<?> e) {
            writeString(e.name(), sb);
        } else if (value instanceof LocalDateTime dt) {
            writeString(dt.toString(), sb);
        } else if (value instanceof Map<?, ?> map) {
            writeMap(map, sb);
        } else if (value instanceof Collection<?> collection) {
            writeCollection(collection, sb);
        } else {
            // Fallback: treat unknown objects as strings (defensive; should not
            // normally happen because controllers convert models to Maps first).
            writeString(value.toString(), sb);
        }
    }

    private static void writeMap(Map<?, ?> map, StringBuilder sb) {
        sb.append("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            writeString(String.valueOf(entry.getKey()), sb);
            sb.append(":");
            write(entry.getValue(), sb);
        }
        sb.append("}");
    }

    private static void writeCollection(Collection<?> collection, StringBuilder sb) {
        sb.append("[");
        boolean first = true;
        for (Object item : collection) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            write(item, sb);
        }
        sb.append("]");
    }

    private static void writeString(String s, StringBuilder sb) {
        sb.append("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append("\"");
    }

    /**
     * Very small, forgiving JSON parser for request bodies. Supports flat
     * JSON objects of strings/numbers/booleans/null, which is all the
     * request bodies in this project ever contain (e.g. {"username":"bob","password":"secret"}).
     * For anything more nested, request bodies in this project use query
     * params instead - kept intentionally simple.
     */
    public static Map<String, Object> parseFlatObject(String json) {
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        if (json == null || json.isBlank()) {
            return result;
        }
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) {
            trimmed = trimmed.substring(1);
        }
        if (trimmed.endsWith("}")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }

        int i = 0;
        int len = trimmed.length();
        while (i < len) {
            // skip whitespace/commas
            while (i < len && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ',')) {
                i++;
            }
            if (i >= len) break;

            // read key (quoted string)
            if (trimmed.charAt(i) != '"') break;
            int keyStart = ++i;
            StringBuilder key = new StringBuilder();
            while (i < len && trimmed.charAt(i) != '"') {
                key.append(trimmed.charAt(i));
                i++;
            }
            i++; // closing quote

            // skip whitespace and colon
            while (i < len && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ':')) {
                i++;
            }

            // read value
            Object value;
            if (i < len && trimmed.charAt(i) == '"') {
                i++; // opening quote
                StringBuilder val = new StringBuilder();
                while (i < len && trimmed.charAt(i) != '"') {
                    char c = trimmed.charAt(i);
                    if (c == '\\' && i + 1 < len) {
                        i++;
                        char next = trimmed.charAt(i);
                        switch (next) {
                            case 'n': val.append('\n'); break;
                            case 't': val.append('\t'); break;
                            case 'r': val.append('\r'); break;
                            case '"': val.append('"'); break;
                            case '\\': val.append('\\'); break;
                            default: val.append(next);
                        }
                    } else {
                        val.append(c);
                    }
                    i++;
                }
                i++; // closing quote
                value = val.toString();
            } else {
                StringBuilder val = new StringBuilder();
                while (i < len && trimmed.charAt(i) != ',' && trimmed.charAt(i) != '}') {
                    val.append(trimmed.charAt(i));
                    i++;
                }
                String raw = val.toString().trim();
                if (raw.equals("null")) {
                    value = null;
                } else if (raw.equals("true") || raw.equals("false")) {
                    value = Boolean.parseBoolean(raw);
                } else {
                    try {
                        value = Long.parseLong(raw);
                    } catch (NumberFormatException e) {
                        value = raw; // fallback: keep as string
                    }
                }
            }
            result.put(key.toString(), value);
        }
        return result;
    }
}
