package api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.KetersediaanAlat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Memanggil GET /ketersediaan di application-tier. */
public class KetersediaanApi {

    private final ApiClient client = new ApiClient();

    public List<KetersediaanAlat> ambilSemua() throws ApiError {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("per_page", "200");

        JsonArray data = client.get("/ketersediaan", query).getAsJsonArray("data");
        List<KetersediaanAlat> hasil = new ArrayList<>();
        for (JsonElement el : data) {
            JsonObject o = el.getAsJsonObject();
            hasil.add(new KetersediaanAlat(
                Json.lng(o, "id_alat"),
                Json.str(o, "kode_alat"),
                Json.str(o, "nama_alat"),
                Json.str(o, "kategori"),
                Json.integer(o, "jumlah_total"),
                Json.integer(o, "sedang_disewa"),
                Json.integer(o, "dalam_perawatan"),
                Json.integer(o, "tidak_layak")
            ));
        }
        return hasil;
    }
}
