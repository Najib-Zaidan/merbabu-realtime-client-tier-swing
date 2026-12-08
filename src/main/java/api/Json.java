package api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Pembaca nilai JSON yang aman terhadap field kosong (null). */
final class Json {

    private Json() { }

    static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? "" : e.getAsString();
    }

    static int integer(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? 0 : e.getAsInt();
    }

    static long lng(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? 0L : e.getAsLong();
    }

    static Long lngOrNull(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return (e == null || e.isJsonNull()) ? null : e.getAsLong();
    }
}
