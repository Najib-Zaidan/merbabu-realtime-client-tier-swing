package model;

/** Satu baris tabel kategori_alat. toString dipakai JComboBox. */
public record Kategori(long id, String nama) {
    @Override
    public String toString() { return nama; }
}
