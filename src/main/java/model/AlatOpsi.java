package model;

/** Pilihan alat untuk dropdown pada form. */
public class AlatOpsi {

    private final long idAlat;
    private final String kodeAlat;
    private final String namaAlat;
    private final int jumlahTotal;

    public AlatOpsi(long idAlat, String kodeAlat, String namaAlat, int jumlahTotal) {
        this.idAlat = idAlat;
        this.kodeAlat = kodeAlat;
        this.namaAlat = namaAlat;
        this.jumlahTotal = jumlahTotal;
    }

    public long getIdAlat() { return idAlat; }
    public String getKodeAlat() { return kodeAlat; }
    public String getNamaAlat() { return namaAlat; }
    public int getJumlahTotal() { return jumlahTotal; }

    @Override
    public String toString() {
        return kodeAlat + " - " + namaAlat;
    }
}
