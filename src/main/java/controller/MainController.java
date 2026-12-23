package controller;

import view.MainFrame;
import view.pages.AlatPanel;
import view.pages.DashboardPanel;
import view.pages.KetersediaanPanel;
import view.pages.PemeliharaanPanel;
import view.pages.PenyewaPanel;
import view.pages.PlaceholderPanel;

/**
 * Menyusun halaman-halaman aplikasi dan menghubungkan tiap halaman dengan controller-nya.
 * Halaman yang belum dikerjakan memakai PlaceholderPanel; ganti saat modulnya selesai.
 * Data sebuah halaman dimuat setiap kali halaman itu dibuka.
 */
public class MainController {

    private final MainFrame frame;
    private KetersediaanController ketersediaan;
    private PemeliharaanController pemeliharaan;

    public MainController(MainFrame frame) {
        this.frame = frame;
        daftarkanHalaman();
        frame.setOnPageShown(this::onHalamanDibuka);
        frame.showPage("dashboard");
    }

    private void daftarkanHalaman() {
        frame.addPage("dashboard", "Dashboard", new DashboardPanel());

        // Master Data (Najib Zaidan)
        frame.addPage("alat", "Data Alat", new AlatPanel());
        frame.addPage("penyewa", "Data Penyewa", new PenyewaPanel());

        // Operasional Penyewaan (Maulana Al Alim Munandar)
        frame.addPage("penyewaan", "Data Penyewaan", new PlaceholderPanel("Data Penyewaan"));
        frame.addPage("pengembalian", "Pengembalian Alat", new PlaceholderPanel("Pengembalian Alat"));

        // Pengawasan (Mahesa Dziaulhaq)
        KetersediaanPanel panelKetersediaan = new KetersediaanPanel();
        ketersediaan = new KetersediaanController(panelKetersediaan);
        frame.addPage("ketersediaan", "Ketersediaan Alat", panelKetersediaan);

        PemeliharaanPanel panelPemeliharaan = new PemeliharaanPanel();
        pemeliharaan = new PemeliharaanController(panelPemeliharaan);
        frame.addPage("pemeliharaan", "Pemeliharaan Alat", panelPemeliharaan);
    }

    private void onHalamanDibuka(String key) {
        switch (key) {
            case "ketersediaan" -> ketersediaan.muatData();
            case "pemeliharaan" -> pemeliharaan.muat();
            default -> { }
        }
    }
}
