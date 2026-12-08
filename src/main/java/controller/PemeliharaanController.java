package controller;

import api.ApiError;
import api.PemeliharaanApi;
import model.HalamanData;
import model.Pemeliharaan;
import view.pages.PemeliharaanFormDialog;
import view.pages.PemeliharaanPanel;
import worker.ApiWorker;

import java.util.Map;

/**
 * Menghubungkan PemeliharaanPanel (view) dengan PemeliharaanApi (application-tier).
 * Semua panggilan API dijalankan lewat ApiWorker (SwingWorker) agar UI tidak freeze.
 */
public class PemeliharaanController implements PemeliharaanPanel.Listener {

    private static final int PER_HALAMAN = 10;

    private final PemeliharaanPanel view;
    private final PemeliharaanApi api = new PemeliharaanApi();

    private String search = "";
    private String status = "";
    private String jenis = "";
    private int halaman = 1;

    public PemeliharaanController(PemeliharaanPanel view) {
        this.view = view;
        this.view.setListener(this);
    }

    /** Memuat ulang dengan filter dan halaman terakhir. */
    public void muat() {
        muat(search, status, jenis, halaman);
    }

    @Override
    public void muat(String search, String status, String jenis, int halaman) {
        this.search = search;
        this.status = status;
        this.jenis = jenis;
        this.halaman = halaman;

        view.tampilkanLoading(true);
        new ApiWorker<>(
            () -> api.daftar(search, status, jenis, halaman, PER_HALAMAN),
            this::onDataDimuat,
            this::onGagal
        ).execute();
    }

    private void onDataDimuat(HalamanData<Pemeliharaan> data) {
        // Halaman terakhir kosong setelah penghapusan: mundur satu halaman.
        if (data.getItems().isEmpty() && data.getTotal() > 0 && halaman > 1) {
            muat(search, status, jenis, data.getTotalHalaman());
            return;
        }
        view.tampilkanData(data);
        view.tampilkanLoading(false);
    }

    @Override
    public void tambah() {
        bukaForm(null);
    }

    @Override
    public void ubah(Pemeliharaan p) {
        bukaForm(p);
    }

    private void bukaForm(Pemeliharaan awal) {
        view.tampilkanLoading(true);
        new ApiWorker<>(
            api::opsiAlat,
            alat -> {
                view.tampilkanLoading(false);
                view.bukaForm(alat, awal, this::simpan);
            },
            this::onGagal
        ).execute();
    }

    private void simpan(Pemeliharaan p, PemeliharaanFormDialog form) {
        form.setSedangMenyimpan(true);
        boolean baru = p.getIdPemeliharaan() == 0;
        new ApiWorker<>(
            () -> baru ? api.tambah(p) : api.ubah(p),
            hasil -> {
                form.dispose();
                muat();
                view.tampilkanInfo(baru ? "Data pemeliharaan berhasil ditambahkan." : "Data pemeliharaan berhasil diperbarui.");
            },
            e -> {
                form.setSedangMenyimpan(false);
                if (e instanceof ApiError ae) {
                    form.tampilkanKesalahan(ae.getMessage(), ae.getErrors());
                } else {
                    form.tampilkanKesalahan(String.valueOf(e.getMessage()), Map.of());
                }
            }
        ).execute();
    }

    @Override
    public void hapus(Pemeliharaan p) {
        view.tampilkanLoading(true);
        new ApiWorker<>(
            () -> { api.hapus(p.getIdPemeliharaan()); return Boolean.TRUE; },
            ok -> {
                view.tampilkanLoading(false);
                muat();
            },
            this::onGagal
        ).execute();
    }

    private void onGagal(Exception e) {
        view.tampilkanLoading(false);
        view.tampilkanError(e.getMessage() == null ? e.toString() : e.getMessage());
    }
}
