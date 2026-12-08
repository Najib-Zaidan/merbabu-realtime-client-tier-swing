package model;

/**
 * Satu baris ketersediaan alat (sesuai view v_ketersediaan_alat di data-tier).
 * tersedia = jumlahTotal - sedangDisewa - dalamPerawatan - tidakLayak
 */
public class KetersediaanAlat {

    private final long idAlat;
    private final String kodeAlat;
    private final String namaAlat;
    private final String kategori;
    private final int jumlahTotal;
    private final int sedangDisewa;
    private final int dalamPerawatan;
    private final int tidakLayak;

    public KetersediaanAlat(long idAlat, String kodeAlat, String namaAlat, String kategori,
                            int jumlahTotal, int sedangDisewa, int dalamPerawatan, int tidakLayak) {
        this.idAlat = idAlat;
        this.kodeAlat = kodeAlat;
        this.namaAlat = namaAlat;
        this.kategori = kategori;
        this.jumlahTotal = jumlahTotal;
        this.sedangDisewa = sedangDisewa;
        this.dalamPerawatan = dalamPerawatan;
        this.tidakLayak = tidakLayak;
    }

    public long getIdAlat() { return idAlat; }
    public String getKodeAlat() { return kodeAlat; }
    public String getNamaAlat() { return namaAlat; }
    public String getKategori() { return kategori; }
    public int getJumlahTotal() { return jumlahTotal; }
    public int getSedangDisewa() { return sedangDisewa; }
    public int getDalamPerawatan() { return dalamPerawatan; }
    public int getTidakLayak() { return tidakLayak; }

    public int getTersedia() {
        return Math.max(0, jumlahTotal - sedangDisewa - dalamPerawatan - tidakLayak);
    }

    /** Status turunan: Tersedia, Terbatas (sisa kurang dari 20% total), atau Habis. */
    public String getStatus() {
        int tersedia = getTersedia();
        if (tersedia == 0) return "Habis";
        if (jumlahTotal > 0 && tersedia * 5 < jumlahTotal) return "Terbatas";
        return "Tersedia";
    }
}
