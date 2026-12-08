package model;

import java.util.List;

/** Ringkasan angka untuk kartu statistik di halaman Ketersediaan Alat. */
public class RingkasanKetersediaan {

    public final int jenisAlat;
    public final int totalUnit;
    public final int tersedia;
    public final int sedangDisewa;
    public final int dalamPerawatan;

    private RingkasanKetersediaan(int jenisAlat, int totalUnit, int tersedia, int sedangDisewa, int dalamPerawatan) {
        this.jenisAlat = jenisAlat;
        this.totalUnit = totalUnit;
        this.tersedia = tersedia;
        this.sedangDisewa = sedangDisewa;
        this.dalamPerawatan = dalamPerawatan;
    }

    public static RingkasanKetersediaan dari(List<KetersediaanAlat> data) {
        int total = 0, tersedia = 0, disewa = 0, perawatan = 0;
        for (KetersediaanAlat a : data) {
            total += a.getJumlahTotal();
            tersedia += a.getTersedia();
            disewa += a.getSedangDisewa();
            perawatan += a.getDalamPerawatan();
        }
        return new RingkasanKetersediaan(data.size(), total, tersedia, disewa, perawatan);
    }
}
