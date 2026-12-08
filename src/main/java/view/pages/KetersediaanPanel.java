package view.pages;

import model.KetersediaanAlat;
import model.RingkasanKetersediaan;
import view.components.AppColors;
import view.components.BadgeCellRenderer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/**
 * Halaman Ketersediaan Alat (view saja): kartu ringkasan, filter, dan tabel.
 * Tidak mengambil data sendiri; data dikirim oleh KetersediaanController.
 */
public class KetersediaanPanel extends JPanel {

    private static final String[] KOLOM = {
        "Kode", "Nama Alat", "Kategori", "Total", "Disewa",
        "Perawatan", "Tidak Layak", "Tersedia", "Status"
    };
    private static final int KOL_STATUS = 8;
    private static final String SEMUA_KATEGORI = "Semua Kategori";
    private static final String SEMUA_STATUS = "Semua Status";

    private final NumberFormat angka = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));

    private final JLabel lblTotal = new JLabel("-");
    private final JLabel lblTersedia = new JLabel("-");
    private final JLabel lblDisewa = new JLabel("-");
    private final JLabel lblPerawatan = new JLabel("-");

    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbKategori = new JComboBox<>(new String[]{SEMUA_KATEGORI});
    private final JComboBox<String> cmbStatus =
        new JComboBox<>(new String[]{SEMUA_STATUS, "Tersedia", "Terbatas", "Habis"});
    private final JButton btnRefresh = new JButton("Muat Ulang");
    private final JProgressBar progress = new JProgressBar();
    private final JLabel lblRealtime = new JLabel();
    private final JLabel lblJumlah = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) {
            return (column >= 3 && column <= 7) ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    private Runnable onRefresh = () -> { };
    private boolean memperbaruiFilter = false;

    public KetersediaanPanel() {
        setBackground(AppColors.BACKGROUND);
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(buatJudul());
        atas.add(Box.createVerticalStrut(20));
        atas.add(buatKartuRingkasan());
        atas.add(Box.createVerticalStrut(18));
        atas.add(buatToolbar());

        add(atas, BorderLayout.NORTH);
        add(buatKartuTabel(), BorderLayout.CENTER);

        setRealtimeTerhubung(false);
        pasangListener();
    }

    // ---------------------------------------------------------------- API untuk controller

    public void setOnRefresh(Runnable onRefresh) {
        this.onRefresh = onRefresh;
    }

    public void tampilkanLoading(boolean loading) {
        progress.setVisible(loading);
        btnRefresh.setEnabled(!loading);
        btnRefresh.setText(loading ? "Memuat..." : "Muat Ulang");
    }

    public void tampilkanData(List<KetersediaanAlat> data) {
        model.setRowCount(0);
        TreeSet<String> kategori = new TreeSet<>();
        for (KetersediaanAlat a : data) {
            model.addRow(new Object[]{
                a.getKodeAlat(), a.getNamaAlat(), a.getKategori(),
                a.getJumlahTotal(), a.getSedangDisewa(), a.getDalamPerawatan(),
                a.getTidakLayak(), a.getTersedia(), a.getStatus()
            });
            kategori.add(a.getKategori());
        }

        memperbaruiFilter = true;
        Object dipilih = cmbKategori.getSelectedItem();
        cmbKategori.removeAllItems();
        cmbKategori.addItem(SEMUA_KATEGORI);
        kategori.forEach(cmbKategori::addItem);
        if (dipilih != null) cmbKategori.setSelectedItem(dipilih);
        if (cmbKategori.getSelectedItem() == null) cmbKategori.setSelectedIndex(0);
        memperbaruiFilter = false;

        terapkanFilter();
    }

    public void tampilkanRingkasan(RingkasanKetersediaan r) {
        lblTotal.setText(angka.format(r.totalUnit));
        lblTersedia.setText(angka.format(r.tersedia));
        lblDisewa.setText(angka.format(r.sedangDisewa));
        lblPerawatan.setText(angka.format(r.dalamPerawatan));
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    /** Dipanggil nanti saat koneksi WebSocket tersambung atau terputus. */
    public void setRealtimeTerhubung(boolean terhubung) {
        lblRealtime.setText(terhubung ? "\u25CF Realtime: terhubung" : "\u25CF Realtime: belum terhubung");
        lblRealtime.setForeground(terhubung ? AppColors.FOREST_GREEN : new Color(176, 58, 46));
    }

    // ---------------------------------------------------------------- penyusun tampilan

    private JPanel buatJudul() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul = new JLabel("Ketersediaan Alat");
        judul.setFont(new Font("SansSerif", Font.BOLD, 25));
        judul.setForeground(AppColors.TEXT_PRIMARY);

        JLabel deskripsi = new JLabel("Pantau stok alat: yang tersedia, sedang disewa, dan dalam perawatan.");
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deskripsi.setForeground(AppColors.TEXT_SECONDARY);

        panel.add(judul);
        panel.add(Box.createVerticalStrut(7));
        panel.add(deskripsi);
        return panel;
    }

    private JPanel buatKartuRingkasan() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        panel.add(buatKartu("Total Unit", "Seluruh unit alat terdaftar", lblTotal, AppColors.TEXT_PRIMARY));
        panel.add(buatKartu("Tersedia", "Siap disewa saat ini", lblTersedia, AppColors.FOREST_GREEN));
        panel.add(buatKartu("Sedang Disewa", "Sedang dibawa penyewa", lblDisewa, new Color(150, 105, 25)));
        panel.add(buatKartu("Dalam Perawatan", "Sedang diperbaiki atau diperiksa", lblPerawatan, new Color(176, 58, 46)));
        return panel;
    }

    private JPanel buatKartu(String judul, String keterangan, JLabel nilai, Color warna) {
        JPanel kartu = new JPanel();
        kartu.setBackground(AppColors.WHITE);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(16, 17, 16, 12)
        ));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblJudul.setForeground(AppColors.TEXT_SECONDARY);

        nilai.setFont(new Font("SansSerif", Font.BOLD, 25));
        nilai.setForeground(warna);

        JLabel lblKet = new JLabel(keterangan);
        lblKet.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblKet.setForeground(AppColors.TEXT_SECONDARY);

        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(nilai);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(lblKet);
        return kartu;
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

        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode atau nama alat...");
        txtCari.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtCari.setPreferredSize(new Dimension(280, 36));

        cmbKategori.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbStatus.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbKategori.setPreferredSize(new Dimension(170, 36));
        cmbStatus.setPreferredSize(new Dimension(140, 36));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(txtCari);
        kiri.add(cmbKategori);
        kiri.add(cmbStatus);

        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setPreferredSize(new Dimension(90, 6));

        btnRefresh.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRefresh.setBackground(AppColors.FOREST_GREEN);
        btnRefresh.setForeground(AppColors.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.setPreferredSize(new Dimension(120, 36));

        lblRealtime.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kanan.setOpaque(false);
        kanan.add(lblRealtime);
        kanan.add(progress);
        kanan.add(btnRefresh);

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
        table.setRowSorter(sorter);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(AppColors.BACKGROUND);
        table.getTableHeader().setForeground(AppColors.TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 3; i <= 6; i++) table.getColumnModel().getColumn(i).setCellRenderer(tengah);

        DefaultTableCellRenderer tersedia = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setFont(new Font("SansSerif", Font.BOLD, 13));
                setForeground(AppColors.FOREST_GREEN);
                return this;
            }
        };
        tersedia.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(7).setCellRenderer(tersedia);
        table.getColumnModel().getColumn(KOL_STATUS).setCellRenderer(new BadgeCellRenderer(KetersediaanPanel::warnaStatus));

        int[] lebar = {80, 230, 150, 70, 70, 90, 100, 90, 110};
        for (int i = 0; i < lebar.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(238, 241, 239)));
        scroll.getViewport().setBackground(AppColors.WHITE);

        lblJumlah.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblJumlah.setForeground(AppColors.TEXT_SECONDARY);

        kartu.add(scroll, BorderLayout.CENTER);
        kartu.add(lblJumlah, BorderLayout.SOUTH);
        return kartu;
    }

    // ---------------------------------------------------------------- filter dan event

    private void pasangListener() {
        btnRefresh.addActionListener(e -> onRefresh.run());
        cmbKategori.addActionListener(e -> { if (!memperbaruiFilter) terapkanFilter(); });
        cmbStatus.addActionListener(e -> terapkanFilter());
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });
    }

    private void terapkanFilter() {
        final String kata = txtCari.getText().trim().toLowerCase();
        final String kategori = (String) cmbKategori.getSelectedItem();
        final String status = (String) cmbStatus.getSelectedItem();

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                String kode = e.getStringValue(0).toLowerCase();
                String nama = e.getStringValue(1).toLowerCase();
                boolean cocokKata = kata.isEmpty() || kode.contains(kata) || nama.contains(kata);
                boolean cocokKategori = kategori == null || SEMUA_KATEGORI.equals(kategori)
                    || kategori.equals(e.getStringValue(2));
                boolean cocokStatus = status == null || SEMUA_STATUS.equals(status)
                    || status.equals(e.getStringValue(KOL_STATUS));
                return cocokKata && cocokKategori && cocokStatus;
            }
        });
        lblJumlah.setText("Menampilkan " + table.getRowCount() + " dari " + model.getRowCount() + " jenis alat");
    }

    // ---------------------------------------------------------------- warna status

    private static Color[] warnaStatus(String status) {
        return switch (status) {
            case "Tersedia" -> new Color[]{AppColors.SAGE, AppColors.FOREST_GREEN};
            case "Terbatas" -> new Color[]{new Color(253, 243, 222), new Color(150, 105, 25)};
            default -> new Color[]{new Color(252, 232, 230), new Color(176, 58, 46)};
        };
    }
}
