package api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.HalamanData;
import model.Penyewa;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Memanggil endpoint /penyewa di application-tier. */
public class PenyewaApi {

    private final ApiClient client = new ApiClient();

    public HalamanData<Penyewa> daftar(String search, int halaman, int perHalaman) throws ApiError {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("search", search);
        query.put("page", String.valueOf(halaman));
        query.put("per_page", String.valueOf(perHalaman));

        JsonObject res = client.get("/penyewa", query);
        List<Penyewa> items = new ArrayList<>();
        for (JsonElement el : res.getAsJsonArray("data")) {
            JsonObject o = el.getAsJsonObject();
            items.add(new Penyewa(Json.lng(o, "id_penyewa"), Json.str(o, "nama_penyewa"),
                Json.str(o, "no_identitas"), Json.str(o, "no_telepon"),
                Json.str(o, "email"), Json.str(o, "alamat")));
        }
        JsonObject meta = res.getAsJsonObject("meta");
        return new HalamanData<>(items, Json.integer(meta, "page"), Json.integer(meta, "per_page"),
            Json.integer(meta, "total"), Json.integer(meta, "total_pages"));
    }

    /** Menambah jika id = 0, selain itu mengubah. */
    public void simpan(Penyewa p) throws ApiError {
        JsonObject o = new JsonObject();
        o.addProperty("nama_penyewa", p.nama());
        o.addProperty("no_identitas", p.noIdentitas());
        o.addProperty("no_telepon", p.telepon());
        o.addProperty("email", p.email());
        o.addProperty("alamat", p.alamat());
        if (p.id() == 0) {
            client.post("/penyewa", o);
        } else {
            client.put("/penyewa/" + p.id(), o);
        }
    }

    public void hapus(long id) throws ApiError {
        client.delete("/penyewa/" + id);
    }
}
