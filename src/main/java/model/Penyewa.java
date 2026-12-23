package model;

/** Satu baris data_penyewa. id = 0 berarti belum tersimpan. */
public record Penyewa(long id, String nama, String noIdentitas, String telepon, String email, String alamat) { }
