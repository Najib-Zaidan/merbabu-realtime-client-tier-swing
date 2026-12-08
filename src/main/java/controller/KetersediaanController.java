package controller;

import api.KetersediaanApi;
import model.KetersediaanAlat;
import model.RingkasanKetersediaan;
import view.pages.KetersediaanPanel;
import worker.KetersediaanLoadWorker;

import java.util.List;

/** Menghubungkan KetersediaanPanel (view) dengan data (model/api) lewat worker. */
public class KetersediaanController {

    private final KetersediaanPanel view;
    private final KetersediaanApi api = new KetersediaanApi();

    public KetersediaanController(KetersediaanPanel view) {
        this.view = view;
        this.view.setOnRefresh(this::muatData);
    }

    public void muatData() {
        view.tampilkanLoading(true);
        new KetersediaanLoadWorker(api, this::onDataDimuat, this::onGagal).execute();
    }

    private void onDataDimuat(List<KetersediaanAlat> data) {
        view.tampilkanData(data);
        view.tampilkanRingkasan(RingkasanKetersediaan.dari(data));
        view.tampilkanLoading(false);
    }

    private void onGagal(Exception e) {
        view.tampilkanLoading(false);
        view.tampilkanError("Gagal memuat data: " + e.getMessage());
    }
}
