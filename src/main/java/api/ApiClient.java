package api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Klien HTTP ke application-tier (PHP). Semua method memblokir, jadi harus dipanggil
 * dari worker (thread latar), bukan dari Event Dispatch Thread.
 *
 * Alamat server dapat diubah tanpa mengubah kode: java -Dmerbabu.api=http://192.168.1.10:8080 ...
 */
public class ApiClient {

    private static final String BASE_URL =
        System.getProperty("merbabu.api", "http://127.0.0.1:8080");

    private static final HttpClient HTTP = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1) // PHP built-in server tidak cocok dengan upgrade HTTP/2 (h2c) milik Java
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    public JsonObject get(String path, Map<String, String> query) throws ApiError {
        return kirim(HttpRequest.newBuilder(URI.create(BASE_URL + path + queryString(query))).GET());
    }

    public JsonObject post(String path, JsonObject body) throws ApiError {
        return kirim(HttpRequest.newBuilder(URI.create(BASE_URL + path))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)));
    }

    public JsonObject put(String path, JsonObject body) throws ApiError {
        return kirim(HttpRequest.newBuilder(URI.create(BASE_URL + path))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)));
    }

    public JsonObject delete(String path) throws ApiError {
        return kirim(HttpRequest.newBuilder(URI.create(BASE_URL + path)).DELETE());
    }

    // ------------------------------------------------------------------

    private JsonObject kirim(HttpRequest.Builder builder) throws ApiError {
        HttpResponse<String> res;
        try {
            res = HTTP.send(builder.timeout(Duration.ofSeconds(20)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace(); // detail penyebab muncul di terminal untuk debugging
            throw new ApiError(0, "Tidak dapat terhubung ke application-tier (" + BASE_URL
                + "). Pastikan server PHP dan MySQL sudah berjalan.", Map.of());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiError(0, "Permintaan dibatalkan.", Map.of());
        }

        JsonObject body;
        try {
            JsonElement el = JsonParser.parseString(res.body());
            body = el.getAsJsonObject();
        } catch (RuntimeException e) {
            throw new ApiError(res.statusCode(), "Respons server tidak valid (HTTP " + res.statusCode() + ").", Map.of());
        }

        boolean gagal = res.statusCode() >= 400 || "error".equals(Json.str(body, "status"));
        if (gagal) {
            throw new ApiError(res.statusCode(), Json.str(body, "message"), bacaErrors(body));
        }
        return body;
    }

    private Map<String, String> bacaErrors(JsonObject body) {
        Map<String, String> hasil = new LinkedHashMap<>();
        JsonElement el = body.get("errors");
        if (el != null && el.isJsonObject()) {
            el.getAsJsonObject().entrySet().forEach(e -> hasil.put(e.getKey(), e.getValue().getAsString()));
        }
        return hasil;
    }

    private String queryString(Map<String, String> query) {
        if (query == null || query.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("?");
        query.forEach((k, v) -> {
            if (v != null && !v.isEmpty()) {
                if (sb.length() > 1) sb.append('&');
                sb.append(URLEncoder.encode(k, StandardCharsets.UTF_8)).append('=')
                  .append(URLEncoder.encode(v, StandardCharsets.UTF_8));
            }
        });
        return sb.length() == 1 ? "" : sb.toString();
    }
}
