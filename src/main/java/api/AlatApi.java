package api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.Alat;
import model.HalamanData;
import model.Kategori;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Memanggil endpoint /alat dan /kategori di application-tier. */
public class AlatApi {

    private final ApiClient client = new ApiClient();

    public HalamanData<Alat> daftar(String search, int halaman, int perHalaman) throws ApiError {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("search", search);
        query.put("page", String.valueOf(halaman));
        query.put("per_page", String.valueOf(perHalaman));

        JsonObject res = client.get("/alat", query);
        List<Alat> items = new ArrayList<>();
        for (JsonElement el : res.getAsJsonArray("data")) {
            items.add(dariJson(el.getAsJsonObject()));
        }
        JsonObject meta = res.getAsJsonObject("meta");
        return new HalamanData<>(items, Json.integer(meta, "page"), Json.integer(meta, "per_page"),
            Json.integer(meta, "total"), Json.integer(meta, "total_pages"));
    }

    public List<Kategori> daftarKategori() throws ApiError {
        List<Kategori> hasil = new ArrayList<>();
        for (JsonElement el : client.get("/kategori", null).getAsJsonArray("data")) {
            JsonObject o = el.getAsJsonObject();
            hasil.add(new Kategori(Json.lng(o, "id_kategori"), Json.str(o, "nama_kategori")));
        }
        return hasil;
    }

    /** Menambah jika id = 0, selain itu mengubah. */
    public void simpan(Alat a) throws ApiError {
        JsonObject o = new JsonObject();
        o.addProperty("id_kategori", a.idKategori());
        o.addProperty("kode_alat", a.kode());
        o.addProperty("nama_alat", a.nama());
        o.addProperty("merek", a.merek());
        o.addProperty("spesifikasi", a.spesifikasi());
        o.addProperty("jumlah_total", a.jumlah());
        o.addProperty("satuan", a.satuan());
        o.addProperty("foto_alat", a.foto());
        o.addProperty("status_data", a.status());
        if (a.id() == 0) {
            client.post("/alat", o);
        } else {
            client.put("/alat/" + a.id(), o);
        }
    }

    public void nonaktifkan(long id) throws ApiError {
        client.delete("/alat/" + id);
    }

    private Alat dariJson(JsonObject o) {
        return new Alat(Json.lng(o, "id_alat"), Json.lng(o, "id_kategori"), Json.str(o, "kategori"),
            Json.str(o, "kode_alat"), Json.str(o, "nama_alat"), Json.str(o, "merek"),
            Json.str(o, "spesifikasi"), Json.integer(o, "jumlah_total"), Json.str(o, "satuan"),
            Json.str(o, "foto_alat"), Json.str(o, "status_data"));
    }
}
