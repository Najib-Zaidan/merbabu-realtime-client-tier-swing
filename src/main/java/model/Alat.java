package model;

/** Satu baris data_alat beserta nama kategorinya. id = 0 berarti belum tersimpan. */
public record Alat(long id, long idKategori, String kategori, String kode, String nama, String merek,
                   String spesifikasi, int jumlah, String satuan, String foto, String status) { }
