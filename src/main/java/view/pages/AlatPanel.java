package view.pages;

import api.AlatApi;
import api.ApiError;
import model.Alat;
import model.HalamanData;
import view.dialogs.TambahAlatDialog;
import worker.ApiWorker;

import javax.swing.*;

public class AlatPanel extends MasterDataPanel<Alat> {

    public AlatPanel() {
        super("Data Alat", "Kelola inventaris dan informasi perlengkapan pendakian.",
            "TOTAL JENIS ALAT", "Tambah Alat", "Nonaktifkan", "Cari kode atau nama alat...",
            new String[]{"Kode Alat", "Nama Alat", "Kategori", "Merek", "Jumlah", "Satuan", "Status"});
    }

    @Override
    protected HalamanData<Alat> ambil(String cari, int halaman, int perHalaman) throws ApiError {
        return new AlatApi().daftar(cari, halaman, perHalaman);
    }

    @Override
    protected Object[] keBaris(Alat a) {
        return new Object[]{a.kode(), a.nama(), a.kategori(), a.merek(), a.jumlah(), a.satuan(), a.status()};
    }

    /** Daftar kategori diambil dulu dari server, baru dialog dibuka. */
    @Override
    protected void bukaForm(Alat alat) {
        new ApiWorker<>(
            () -> new AlatApi().daftarKategori(),
            kategori -> new TambahAlatDialog(SwingUtilities.getWindowAncestor(this), alat, kategori, this::muat)
                .setVisible(true),
            this::pesanGagal
        ).execute();
    }

    @Override
    protected String pesanKonfirmasi(Alat a) {
        return "Apakah Anda yakin ingin menonaktifkan alat \"" + a.nama() + "\"?";
    }

    @Override
    protected void hapus(Alat a) throws ApiError {
        new AlatApi().nonaktifkan(a.id());
    }
}
