package view.pages;

import api.ApiError;
import api.PenyewaApi;
import model.HalamanData;
import model.Penyewa;
import view.dialogs.TambahPenyewaDialog;

import javax.swing.*;

public class PenyewaPanel extends MasterDataPanel<Penyewa> {

    public PenyewaPanel() {
        super("Data Penyewa", "Kelola informasi dan identitas pelanggan penyewaan alat.",
            "TOTAL PENYEWA", "Tambah Penyewa", "Hapus", "Cari nama, identitas, atau telepon...",
            new String[]{"ID", "Nama Penyewa", "No. Identitas", "No. Telepon", "Email", "Alamat"});
    }

    @Override
    protected HalamanData<Penyewa> ambil(String cari, int halaman, int perHalaman) throws ApiError {
        return new PenyewaApi().daftar(cari, halaman, perHalaman);
    }

    @Override
    protected Object[] keBaris(Penyewa p) {
        return new Object[]{p.id(), p.nama(), p.noIdentitas(), p.telepon(), p.email(), p.alamat()};
    }

    @Override
    protected void bukaForm(Penyewa penyewa) {
        new TambahPenyewaDialog(SwingUtilities.getWindowAncestor(this), penyewa, this::muat).setVisible(true);
    }

    @Override
    protected String pesanKonfirmasi(Penyewa p) {
        return "Apakah Anda yakin ingin menghapus penyewa \"" + p.nama() + "\"?";
    }

    @Override
    protected void hapus(Penyewa p) throws ApiError {
        new PenyewaApi().hapus(p.id());
    }
}
