package view.pages;

import api.ApiError;
import model.HalamanData;
import view.components.AppColors;
import worker.ApiWorker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.List;

/**
 * Kerangka halaman master data: kartu total, pencarian, tabel, dan pagination di server.
 * Subclass hanya menentukan kolom, sumber data, form, dan aksi hapus.
 */
public abstract class MasterDataPanel<T> extends JPanel {

    private static final int PER_HALAMAN = 20;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField();
    private final JLabel totalLabel = new JLabel("Memuat data...");
    private final JLabel infoLabel = new JLabel(" ");
    private final JButton editButton;
    private final JButton deleteButton;
    private final JButton prevButton = new JButton("Sebelumnya");
    private final JButton nextButton = new JButton("Berikutnya");
    private final Timer jedaCari = new Timer(400, e -> muatDariAwal());

    private List<T> items = List.of();
    private int halaman = 1;
    private int nomorPermintaan;

    protected MasterDataPanel(String judul, String keterangan, String labelTotal, String labelTambah,
                              String labelHapus, String petunjukCari, String[] kolom) {
        setLayout(new BorderLayout(0, 18));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(AppColors.SAGE);
        table.setSelectionForeground(AppColors.TEXT_PRIMARY);
        table.setGridColor(AppColors.BORDER);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(AppColors.SAGE);
        table.getTableHeader().setForeground(AppColors.DEEP_FOREST);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));

        JButton addButton = tombol("+ " + labelTambah, AppColors.FOREST_GREEN);
        editButton = tombol("Edit", AppColors.DEEP_FOREST);
        deleteButton = tombol(labelHapus, new Color(175, 75, 68));
        addButton.addActionListener(e -> bukaForm(null));
        editButton.addActionListener(e -> { T t = terpilih(); if (t != null) bukaForm(t); });
        deleteButton.addActionListener(e -> hapusTerpilih());
        table.getSelectionModel().addListSelectionListener(e -> perbaruiTombol());
        perbaruiTombol();

        add(bagianAtas(judul, keterangan, labelTotal, addButton), BorderLayout.NORTH);
        add(bagianTabel(petunjukCari), BorderLayout.CENTER);

        jedaCari.setRepeats(false);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { jedaCari.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { jedaCari.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { jedaCari.restart(); }
        });

        // Muat ulang setiap kali halaman ditampilkan.
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) muat();
        });
    }

    protected abstract HalamanData<T> ambil(String cari, int halaman, int perHalaman) throws ApiError;
    protected abstract Object[] keBaris(T item);
    protected abstract void bukaForm(T item);
    protected abstract String pesanKonfirmasi(T item);
    protected abstract void hapus(T item) throws ApiError;

    protected void muat() {
        int nomor = ++nomorPermintaan; // respons lama diabaikan
        String cari = searchField.getText().trim();
        int diminta = halaman;
        items = List.of();
        tableModel.setRowCount(0);
        infoLabel.setText("Memuat data...");
        prevButton.setEnabled(false);
        nextButton.setEnabled(false);

        new ApiWorker<HalamanData<T>>(
            () -> ambil(cari, diminta, PER_HALAMAN),
            data -> { if (nomor == nomorPermintaan) tampilkan(data, cari); },
            error -> {
                if (nomor != nomorPermintaan) return;
                infoLabel.setText("Gagal memuat data.");
                totalLabel.setText("-");
                pesanGagal(error);
            }
        ).execute();
    }

    private void tampilkan(HalamanData<T> data, String cari) {
        if (data.getItems().isEmpty() && halaman > 1) {
            halaman--;
            muat();
            return;
        }
        items = data.getItems();
        items.forEach(item -> tableModel.addRow(keBaris(item)));
        if (cari.isEmpty()) totalLabel.setText(String.valueOf(data.getTotal()));
        infoLabel.setText("Halaman " + halaman + " dari " + Math.max(1, data.getTotalHalaman())
            + " (" + data.getTotal() + " data)");
        prevButton.setEnabled(halaman > 1);
        nextButton.setEnabled(halaman < data.getTotalHalaman());
    }

    private void muatDariAwal() {
        halaman = 1;
        muat();
    }

    private T terpilih() {
        int baris = table.getSelectedRow();
        return baris < 0 || baris >= items.size() ? null : items.get(baris);
    }

    private void perbaruiTombol() {
        boolean ada = table.getSelectedRow() >= 0;
        editButton.setEnabled(ada);
        deleteButton.setEnabled(ada);
    }

    private void hapusTerpilih() {
        T item = terpilih();
        if (item == null) return;
        int jawab = JOptionPane.showConfirmDialog(this, pesanKonfirmasi(item), "Konfirmasi",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) return;
        deleteButton.setEnabled(false);
        new ApiWorker<Void>(
            () -> { hapus(item); return null; },
            hasil -> muat(),
            error -> { pesanGagal(error); perbaruiTombol(); }
        ).execute();
    }

    protected void pesanGagal(Exception error) {
        JOptionPane.showMessageDialog(this, error.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel bagianAtas(String judul, String keterangan, String labelTotal, JButton addButton) {
        JLabel title = new JLabel(judul);
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel subtitle = new JLabel(keterangan);
        subtitle.setForeground(AppColors.TEXT_SECONDARY);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        JLabel label = new JLabel(labelTotal);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(AppColors.TEXT_SECONDARY);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        totalLabel.setForeground(AppColors.DEEP_FOREST);
        JPanel card = kartu(16);
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.add(label);
        card.add(totalLabel);

        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setOpaque(false);
        panel.add(top, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel bagianTabel(String petunjukCari) {
        searchField.setPreferredSize(new Dimension(260, 36));
        searchField.putClientProperty("JTextField.placeholderText", petunjukCari);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toolbar.setOpaque(false);
        toolbar.add(searchField);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppColors.WHITE);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        nav.add(prevButton);
        nav.add(nextButton);
        prevButton.addActionListener(e -> { halaman--; muat(); });
        nextButton.addActionListener(e -> { halaman++; muat(); });
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(infoLabel, BorderLayout.WEST);
        bawah.add(nav, BorderLayout.EAST);

        JPanel panel = kartu(20);
        panel.setLayout(new BorderLayout(0, 15));
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel kartu(int jarak) {
        JPanel p = new JPanel();
        p.setBackground(AppColors.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER), new EmptyBorder(jarak, 20, jarak, 20)));
        return p;
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setForeground(AppColors.WHITE);
        b.setBackground(warna);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(11, 16, 11, 16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }
}
