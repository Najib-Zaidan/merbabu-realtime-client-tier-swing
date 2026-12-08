package view.pages;

import model.AlatOpsi;
import model.Pemeliharaan;
import view.components.AppColors;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Form tambah / ubah pemeliharaan. Dialog ini hanya menampilkan dan mengumpulkan input;
 * penyimpanan dilakukan controller lewat callback onSimpan.
 */
public class PemeliharaanFormDialog extends JDialog {

    private static final Map<String, String> LABEL = Map.of(
        "id_alat", "Alat",
        "tanggal_pemeliharaan", "Tanggal",
        "jenis_pemeliharaan", "Jenis",
        "jumlah_unit", "Jumlah unit",
        "status_pemeliharaan", "Status",
        "deskripsi", "Deskripsi",
        "id_petugas", "Petugas"
    );

    private final Pemeliharaan awal;
    private final JComboBox<AlatOpsi> cmbAlat;
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(Pemeliharaan.JENIS);
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JComboBox<String> cmbStatus = new JComboBox<>(Pemeliharaan.STATUS);
    private final JTextArea txtDeskripsi = new JTextArea(4, 20);
    private final JLabel lblKesalahan = new JLabel(" ");
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnBatal = new JButton("Batal");

    public PemeliharaanFormDialog(Window pemilik, List<AlatOpsi> alat, Pemeliharaan awal,
                                  BiConsumer<Pemeliharaan, PemeliharaanFormDialog> onSimpan) {
        super(pemilik, awal == null ? "Tambah Pemeliharaan" : "Ubah Pemeliharaan", ModalityType.APPLICATION_MODAL);
        this.awal = awal;
        this.cmbAlat = new JComboBox<>(alat.toArray(new AlatOpsi[0]));

        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.WHITE);
        add(buatForm(), BorderLayout.CENTER);
        add(buatTombol(), BorderLayout.SOUTH);

        isiNilaiAwal();

        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> onSimpan.accept(ambilData(), this));
        getRootPane().setDefaultButton(btnSimpan);

        setSize(480, 660);
        setResizable(false);
        setLocationRelativeTo(pemilik);
    }

    // ---------------------------------------------------------------- API untuk controller

    public void setSedangMenyimpan(boolean menyimpan) {
        btnSimpan.setEnabled(!menyimpan);
        btnBatal.setEnabled(!menyimpan);
        btnSimpan.setText(menyimpan ? "Menyimpan..." : "Simpan");
        if (menyimpan) lblKesalahan.setText(" ");
    }

    public void tampilkanKesalahan(String pesan, Map<String, String> perField) {
        StringBuilder sb = new StringBuilder("<html><div style='width:390px'>");
        sb.append(escape(pesan));
        perField.forEach((k, v) -> sb.append("<br>\u2022 <b>").append(LABEL.getOrDefault(k, k))
            .append("</b>: ").append(escape(v)));
        sb.append("</div></html>");
        lblKesalahan.setText(sb.toString());
        pack2();
    }

    // ---------------------------------------------------------------- penyusun tampilan

    private JPanel buatForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(AppColors.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 25, 10, 25));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 4, 0);

        tambahBaris(panel, g, "Alat", cmbAlat);
        tambahBaris(panel, g, "Tanggal (YYYY-MM-DD)", txtTanggal);
        tambahBaris(panel, g, "Jenis pemeliharaan", cmbJenis);
        tambahBaris(panel, g, "Jumlah unit", spnJumlah);
        tambahBaris(panel, g, "Status", cmbStatus);

        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        txtDeskripsi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane scrollDeskripsi = new JScrollPane(txtDeskripsi);
        scrollDeskripsi.setPreferredSize(new Dimension(100, 90));
        scrollDeskripsi.setMinimumSize(new Dimension(100, 90));
        tambahBaris(panel, g, "Deskripsi", scrollDeskripsi);

        lblKesalahan.setForeground(new Color(176, 58, 46));
        lblKesalahan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblKesalahan.setVerticalAlignment(SwingConstants.TOP);
        g.insets = new Insets(4, 0, 0, 0);
        panel.add(lblKesalahan, g);

        // Pengisi: sisa ruang vertikal dibuang ke bawah, bukan memusatkan isi form.
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        JPanel pengisi = new JPanel();
        pengisi.setOpaque(false);
        panel.add(pengisi, g);
        return panel;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints g, String label, JComponent input) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(AppColors.TEXT_SECONDARY);
        g.insets = new Insets(0, 0, 4, 0);
        panel.add(l, g);

        if (!(input instanceof JScrollPane)) {
            input.setFont(new Font("SansSerif", Font.PLAIN, 13));
            input.setPreferredSize(new Dimension(100, 34));
            input.setMinimumSize(new Dimension(100, 34));
        }
        g.insets = new Insets(0, 0, 14, 0);
        panel.add(input, g);
    }

    private JPanel buatTombol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panel.setBackground(AppColors.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        btnSimpan.setBackground(AppColors.FOREST_GREEN);
        btnSimpan.setForeground(AppColors.WHITE);
        btnSimpan.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setPreferredSize(new Dimension(110, 34));
        btnBatal.setPreferredSize(new Dimension(90, 34));

        panel.add(btnBatal);
        panel.add(btnSimpan);
        return panel;
    }

    private void isiNilaiAwal() {
        if (awal == null) {
            txtTanggal.setText(LocalDate.now().toString());
            return;
        }
        for (int i = 0; i < cmbAlat.getItemCount(); i++) {
            if (cmbAlat.getItemAt(i).getIdAlat() == awal.getIdAlat()) {
                cmbAlat.setSelectedIndex(i);
                break;
            }
        }
        txtTanggal.setText(awal.getTanggal());
        cmbJenis.setSelectedItem(awal.getJenis());
        spnJumlah.setValue(awal.getJumlahUnit());
        cmbStatus.setSelectedItem(awal.getStatus());
        txtDeskripsi.setText(awal.getDeskripsi());
    }

    private Pemeliharaan ambilData() {
        Pemeliharaan p = new Pemeliharaan();
        if (awal != null) {
            p.setIdPemeliharaan(awal.getIdPemeliharaan());
            p.setIdPetugas(awal.getIdPetugas());
        }
        AlatOpsi alat = (AlatOpsi) cmbAlat.getSelectedItem();
        p.setIdAlat(alat == null ? 0 : alat.getIdAlat());
        p.setTanggal(txtTanggal.getText().trim());
        p.setJenis((String) cmbJenis.getSelectedItem());
        p.setJumlahUnit((Integer) spnJumlah.getValue());
        p.setStatus((String) cmbStatus.getSelectedItem());
        p.setDeskripsi(txtDeskripsi.getText().trim());
        return p;
    }

    private void pack2() {
        revalidate();
        repaint();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
