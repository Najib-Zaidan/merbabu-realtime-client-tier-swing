package model;

/** Satu catatan pemeliharaan alat (tabel pemeliharaan_alat). */
public class Pemeliharaan {

    public static final String[] JENIS = {"pemeriksaan", "perawatan", "perbaikan"};
    public static final String[] STATUS = {"dijadwalkan", "proses", "selesai"};

    private long idPemeliharaan;
    private long idAlat;
    private String kodeAlat = "";
    private String namaAlat = "";
    private String tanggal = "";
    private String jenis = JENIS[0];
    private int jumlahUnit = 1;
    private String deskripsi = "";
    private String status = STATUS[0];
    private Long idPetugas;
    private String namaPetugas = "";

    public long getIdPemeliharaan() { return idPemeliharaan; }
    public void setIdPemeliharaan(long v) { this.idPemeliharaan = v; }
    public long getIdAlat() { return idAlat; }
    public void setIdAlat(long v) { this.idAlat = v; }
    public String getKodeAlat() { return kodeAlat; }
    public void setKodeAlat(String v) { this.kodeAlat = v; }
    public String getNamaAlat() { return namaAlat; }
    public void setNamaAlat(String v) { this.namaAlat = v; }
    public String getTanggal() { return tanggal; }
    public void setTanggal(String v) { this.tanggal = v; }
    public String getJenis() { return jenis; }
    public void setJenis(String v) { this.jenis = v; }
    public int getJumlahUnit() { return jumlahUnit; }
    public void setJumlahUnit(int v) { this.jumlahUnit = v; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String v) { this.deskripsi = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public Long getIdPetugas() { return idPetugas; }
    public void setIdPetugas(Long v) { this.idPetugas = v; }
    public String getNamaPetugas() { return namaPetugas; }
    public void setNamaPetugas(String v) { this.namaPetugas = v; }
}
