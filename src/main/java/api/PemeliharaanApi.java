package api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.AlatOpsi;
import model.HalamanData;
import model.Pemeliharaan;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Memanggil endpoint /pemeliharaan di application-tier (CRUD). */
public class PemeliharaanApi {

    private final ApiClient client = new ApiClient();

    public HalamanData<Pemeliharaan> daftar(String search, String status, String jenis,
                                            int halaman, int perHalaman) throws ApiError {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("search", search);
        query.put("status", status);
        query.put("jenis", jenis);
        query.put("page", String.valueOf(halaman));
        query.put("per_page", String.valueOf(perHalaman));

        JsonObject res = client.get("/pemeliharaan", query);
        List<Pemeliharaan> items = new ArrayList<>();
        for (JsonElement el : res.getAsJsonArray("data")) {
            items.add(dariJson(el.getAsJsonObject()));
        }
        JsonObject meta = res.getAsJsonObject("meta");
        return new HalamanData<>(items, Json.integer(meta, "page"), Json.integer(meta, "per_page"),
            Json.integer(meta, "total"), Json.integer(meta, "total_pages"));
    }

    public Pemeliharaan tambah(Pemeliharaan p) throws ApiError {
        return dariJson(client.post("/pemeliharaan", keJson(p)).getAsJsonObject("data"));
    }

    public Pemeliharaan ubah(Pemeliharaan p) throws ApiError {
        return dariJson(client.put("/pemeliharaan/" + p.getIdPemeliharaan(), keJson(p)).getAsJsonObject("data"));
    }

    public void hapus(long id) throws ApiError {
        client.delete("/pemeliharaan/" + id);
    }

    public List<AlatOpsi> opsiAlat() throws ApiError {
        JsonArray data = client.get("/pemeliharaan/opsi-alat", null).getAsJsonArray("data");
        List<AlatOpsi> hasil = new ArrayList<>();
        for (JsonElement el : data) {
            JsonObject o = el.getAsJsonObject();
            hasil.add(new AlatOpsi(Json.lng(o, "id_alat"), Json.str(o, "kode_alat"),
                Json.str(o, "nama_alat"), Json.integer(o, "jumlah_total")));
        }
        return hasil;
    }

    // ------------------------------------------------------------------

    private Pemeliharaan dariJson(JsonObject o) {
        Pemeliharaan p = new Pemeliharaan();
        p.setIdPemeliharaan(Json.lng(o, "id_pemeliharaan"));
        p.setIdAlat(Json.lng(o, "id_alat"));
        p.setKodeAlat(Json.str(o, "kode_alat"));
        p.setNamaAlat(Json.str(o, "nama_alat"));
        p.setTanggal(Json.str(o, "tanggal_pemeliharaan"));
        p.setJenis(Json.str(o, "jenis_pemeliharaan"));
        p.setJumlahUnit(Json.integer(o, "jumlah_unit"));
        p.setDeskripsi(Json.str(o, "deskripsi"));
        p.setStatus(Json.str(o, "status_pemeliharaan"));
        p.setIdPetugas(Json.lngOrNull(o, "id_petugas"));
        p.setNamaPetugas(Json.str(o, "nama_petugas"));
        return p;
    }

    private JsonObject keJson(Pemeliharaan p) {
        JsonObject o = new JsonObject();
        o.addProperty("id_alat", p.getIdAlat());
        o.addProperty("tanggal_pemeliharaan", p.getTanggal());
        o.addProperty("jenis_pemeliharaan", p.getJenis());
        o.addProperty("jumlah_unit", p.getJumlahUnit());
        o.addProperty("deskripsi", p.getDeskripsi());
        o.addProperty("status_pemeliharaan", p.getStatus());
        if (p.getIdPetugas() != null) {
            o.addProperty("id_petugas", p.getIdPetugas());
        }
        return o;
    }
}
