package model;

import java.util.List;

/** Satu halaman hasil dari server (pagination di sisi server). */
public class HalamanData<T> {

    private final List<T> items;
    private final int halaman;
    private final int perHalaman;
    private final int total;
    private final int totalHalaman;

    public HalamanData(List<T> items, int halaman, int perHalaman, int total, int totalHalaman) {
        this.items = items;
        this.halaman = halaman;
        this.perHalaman = perHalaman;
        this.total = total;
        this.totalHalaman = totalHalaman;
    }

    public List<T> getItems() { return items; }
    public int getHalaman() { return halaman; }
    public int getPerHalaman() { return perHalaman; }
    public int getTotal() { return total; }
    public int getTotalHalaman() { return totalHalaman; }
}
