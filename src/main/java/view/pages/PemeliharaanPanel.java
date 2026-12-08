package view.pages;

import model.AlatOpsi;
import model.HalamanData;
import model.Pemeliharaan;
import view.components.AppColors;
import view.components.BadgeCellRenderer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

/**
 * Halaman Pemeliharaan Alat (view saja): filter, tabel server-side, pagination, dan tombol CRUD.
 * Semua aksi diteruskan ke controller lewat Listener.
 */
public class PemeliharaanPanel extends JPanel {

    /** Dipanggil view saat pengguna melakukan aksi. Diimplementasikan oleh controller. */
    public interface Listener {
        void muat(String search, String status, String jenis, int halaman);
        void tambah();
        void ubah(Pemeliharaan p);
        void hapus(Pemeliharaan p);
    }

    private static final String[] KOLOM = {"Kode", "Nama Alat", "Tanggal", "Jenis", "Unit", "Status", "Petugas", "Deskripsi"};
    private static final String SEMUA_STATUS = "Semua Status";
    private static final String SEMUA_JENIS = "Semua Jenis";
    private static final DateTimeFormatter FORMAT_TANGGAL =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(
        new String[]{SEMUA_STATUS, "dijadwalkan", "proses", "selesai"});
    private final JComboBox<String> cmbJenis = new JComboBox<>(
        new String[]{SEMUA_JENIS, "pemeriksaan", "perawatan", "perbaikan"});
    private final JButton btnTambah = new JButton("+ Tambah Data");
    private final JButton btnRefresh = new JButton("Muat Ulang");
    private final JProgressBar progress = new JProgressBar();

    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnSebelum = new JButton("\u2039 Sebelumnya");
    private final JButton btnBerikut = new JButton("Berikutnya \u203A");
    private final JLabel lblHalaman = new JLabel("Halaman 1 dari 1");
    private final JLabel lblInfo = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) { return column == 4 ? Integer.class : String.class; }
    };
    private final JTable table = new JTable(model);
    private final List<Pemeliharaan> baris = new ArrayList<>();
    private final Timer penundaCari;

    private Listener listener;
    private int halaman = 1;
    private int totalHalaman = 1;
    private boolean memperbaruiFilter = false;

    public PemeliharaanPanel() {
        setBackground(AppColors.BACKGROUND);
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        penundaCari = new Timer(450, e -> muatDariAwal());
        penundaCari.setRepeats(false);

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(buatJudul());
        atas.add(Box.createVerticalStrut(18));
        atas.add(buatToolbar());

        add(atas, BorderLayout.NORTH);
        add(buatKartuTabel(), BorderLayout.CENTER);

        pasangListener();
        aturTombolPilihan();
    }

    // ---------------------------------------------------------------- API untuk controller

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void tampilkanLoading(boolean loading) {
        progress.setVisible(loading);
        btnRefresh.setEnabled(!loading);
        btnTambah.setEnabled(!loading);
        btnRefresh.setText(loading ? "Memuat..." : "Muat Ulang");
    }

    public void tampilkanData(HalamanData<Pemeliharaan> data) {
        baris.clear();
        baris.addAll(data.getItems());
        model.setRowCount(0);
        for (Pemeliharaan p : data.getItems()) {
            model.addRow(new Object[]{
                p.getKodeAlat(), p.getNamaAlat(), formatTanggal(p.getTanggal()), p.getJenis(),
                p.getJumlahUnit(), p.getStatus(),
                p.getNamaPetugas().isEmpty() ? "-" : p.getNamaPetugas(), p.getDeskripsi()
            });
        }

        halaman = Math.max(1, data.getHalaman());
        totalHalaman = Math.max(1, data.getTotalHalaman());
        lblHalaman.setText("Halaman " + halaman + " dari " + totalHalaman);
        btnSebelum.setEnabled(halaman > 1);
        btnBerikut.setEnabled(halaman < totalHalaman);

        if (data.getTotal() == 0) {
            lblInfo.setText("Tidak ada data");
        } else {
            int dari = (halaman - 1) * data.getPerHalaman() + 1;
            lblInfo.setText("Menampilkan " + dari + "-" + (dari + data.getItems().size() - 1)
                + " dari " + data.getTotal() + " data");
        }
        aturTombolPilihan();
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public void tampilkanInfo(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Membuka form tambah (awal = null) atau ubah. Penyimpanan ditangani controller lewat onSimpan. */
    public void bukaForm(List<AlatOpsi> alat, Pemeliharaan awal,
                         BiConsumer<Pemeliharaan, PemeliharaanFormDialog> onSimpan) {
        new PemeliharaanFormDialog(SwingUtilities.getWindowAncestor(this), alat, awal, onSimpan).setVisible(true);
    }

    // ---------------------------------------------------------------- penyusun tampilan

    private JPanel buatJudul() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul = new JLabel("Pemeliharaan Alat");
        judul.setFont(new Font("SansSerif", Font.BOLD, 25));
        judul.setForeground(AppColors.TEXT_PRIMARY);

        JLabel deskripsi = new JLabel("Catat pemeriksaan, perawatan, dan perbaikan alat. Status proses mengurangi stok tersedia.");
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deskripsi.setForeground(AppColors.TEXT_SECONDARY);

        panel.add(judul);
        panel.add(Box.createVerticalStrut(7));
        panel.add(deskripsi);
        return panel;
    }

    private JPanel buatToolbar() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(AppColors.WHITE);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode, nama alat, atau deskripsi...");
        txtCari.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtCari.setPreferredSize(new Dimension(280, 36));
        cmbStatus.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbJenis.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbStatus.setPreferredSize(new Dimension(140, 36));
        cmbJenis.setPreferredSize(new Dimension(140, 36));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(txtCari);
        kiri.add(cmbStatus);
        kiri.add(cmbJenis);

        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setPreferredSize(new Dimension(80, 6));

        btnRefresh.setPreferredSize(new Dimension(110, 36));
        btnRefresh.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gayaUtama(btnTambah, 130);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        kanan.add(progress);
        kanan.add(btnRefresh);
        kanan.add(btnTambah);

        panel.add(kiri, BorderLayout.WEST);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatKartuTabel() {
        JPanel kartu = new JPanel(new BorderLayout(0, 10));
        kartu.setBackground(AppColors.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(16, 16, 12, 16)
        ));

        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(AppColors.TEXT_PRIMARY);
        table.setGridColor(new Color(238, 241, 239));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(AppColors.SAGE);
        table.setSelectionForeground(AppColors.TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(AppColors.BACKGROUND);
        table.getTableHeader().setForeground(AppColors.TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(tengah);
        table.getColumnModel().getColumn(5).setCellRenderer(new BadgeCellRenderer(PemeliharaanPanel::warnaStatus));

        int[] lebar = {75, 170, 100, 95, 55, 100, 100, 300};
        for (int i = 0; i < lebar.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(238, 241, 239)));
        scroll.getViewport().setBackground(AppColors.WHITE);

        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfo.setForeground(AppColors.TEXT_SECONDARY);
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
        lblHalaman.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblHalaman.setForeground(AppColors.TEXT_SECONDARY);

        btnUbah.setPreferredSize(new Dimension(80, 32));
        btnHapus.setPreferredSize(new Dimension(80, 32));
        btnHapus.setForeground(new Color(176, 58, 46));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        kiri.add(btnUbah);
        kiri.add(btnHapus);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(btnSebelum);
        kanan.add(lblHalaman);
        kanan.add(btnBerikut);

        JPanel bawah = new JPanel(new BorderLayout(10, 0));
        bawah.setOpaque(false);
        bawah.add(kiri, BorderLayout.WEST);
        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(kanan, BorderLayout.EAST);

        kartu.add(scroll, BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private void gayaUtama(JButton b, int lebar) {
        b.setBackground(AppColors.FOREST_GREEN);
        b.setForeground(AppColors.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(lebar, 36));
    }

    // ---------------------------------------------------------------- event

    private void pasangListener() {
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { penundaCari.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { penundaCari.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { penundaCari.restart(); }
        });
        cmbStatus.addActionListener(e -> { if (!memperbaruiFilter) muatDariAwal(); });
        cmbJenis.addActionListener(e -> { if (!memperbaruiFilter) muatDariAwal(); });

        btnRefresh.addActionListener(e -> muat(halaman));
        btnSebelum.addActionListener(e -> muat(halaman - 1));
        btnBerikut.addActionListener(e -> muat(halaman + 1));
        btnTambah.addActionListener(e -> { if (listener != null) listener.tambah(); });
        btnUbah.addActionListener(e -> {
            Pemeliharaan p = terpilih();
            if (p != null && listener != null) listener.ubah(p);
        });
        btnHapus.addActionListener(e -> konfirmasiHapus());

        table.getSelectionModel().addListSelectionListener(e -> aturTombolPilihan());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && listener != null && terpilih() != null) listener.ubah(terpilih());
            }
        });
    }

    private void muatDariAwal() {
        muat(1);
    }

    private void muat(int halamanTujuan) {
        if (listener == null) return;
        String status = SEMUA_STATUS.equals(cmbStatus.getSelectedItem()) ? "" : (String) cmbStatus.getSelectedItem();
        String jenis = SEMUA_JENIS.equals(cmbJenis.getSelectedItem()) ? "" : (String) cmbJenis.getSelectedItem();
        listener.muat(txtCari.getText().trim(), status, jenis, Math.max(1, halamanTujuan));
    }

    private void konfirmasiHapus() {
        Pemeliharaan p = terpilih();
        if (p == null || listener == null) return;
        int pilihan = JOptionPane.showConfirmDialog(this,
            "Hapus catatan pemeliharaan \"" + p.getNamaAlat() + "\" tanggal " + formatTanggal(p.getTanggal()) + "?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            listener.hapus(p);
        }
    }

    private Pemeliharaan terpilih() {
        int r = table.getSelectedRow();
        return (r < 0 || r >= baris.size()) ? null : baris.get(r);
    }

    private void aturTombolPilihan() {
        boolean ada = terpilih() != null;
        btnUbah.setEnabled(ada);
        btnHapus.setEnabled(ada);
    }

    // ---------------------------------------------------------------- bantuan tampilan

    private static String formatTanggal(String iso) {
        try {
            return LocalDate.parse(iso).format(FORMAT_TANGGAL);
        } catch (RuntimeException e) {
            return iso;
        }
    }

    private static Color[] warnaStatus(String status) {
        return switch (status) {
            case "selesai" -> new Color[]{AppColors.SAGE, AppColors.FOREST_GREEN};
            case "proses" -> new Color[]{new Color(253, 243, 222), new Color(150, 105, 25)};
            default -> new Color[]{new Color(228, 236, 247), new Color(41, 82, 140)};
        };
    }
}
