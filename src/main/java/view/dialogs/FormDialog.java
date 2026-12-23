package view.dialogs;

import api.ApiError;
import view.components.AppColors;
import worker.ApiWorker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Kerangka dialog tambah/edit. Dialog baru ditutup setelah server berhasil menyimpan. */
public abstract class FormDialog extends JDialog {

    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JButton saveButton = new JButton("Simpan");
    private final Runnable onTersimpan;
    private int baris;

    protected FormDialog(Window owner, String judul, Runnable onTersimpan) {
        super(owner, judul, ModalityType.APPLICATION_MODAL);
        this.onTersimpan = onTersimpan;
    }

    protected void addField(String label, JComponent input) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = baris++;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 3, 8);
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(AppColors.TEXT_PRIMARY);
        fields.add(l, gbc);
        gbc.gridy = baris++;
        gbc.insets = new Insets(0, 0, 6, 8);
        fields.add(input, gbc);
    }

    /** Dipanggil subclass setelah semua field ditambahkan. */
    protected void susun(int lebar, int tinggi) {
        fields.setOpaque(false);

        JLabel title = new JLabel(getTitle());
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(AppColors.TEXT_PRIMARY);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(fields, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(atas);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton cancelButton = new JButton("Batal");
        cancelButton.addActionListener(e -> dispose());
        saveButton.setBackground(AppColors.FOREST_GREEN);
        saveButton.setForeground(AppColors.WHITE);
        saveButton.addActionListener(e -> simpan());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(cancelButton);
        actions.add(saveButton);

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(AppColors.BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        setContentPane(panel);
        setSize(lebar, tinggi);
        setLocationRelativeTo(getOwner());
    }

    /** Membaca isi form (di EDT) dan mengembalikan tugas penyimpanan, atau null jika belum valid. */
    protected abstract Tugas buatTugas();

    protected interface Tugas {
        void jalankan() throws ApiError;
    }

    protected void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Data", JOptionPane.WARNING_MESSAGE);
    }

    private void simpan() {
        Tugas tugas = buatTugas();
        if (tugas == null) return;

        saveButton.setEnabled(false);
        new ApiWorker<Void>(
            () -> { tugas.jalankan(); return null; },
            hasil -> { dispose(); onTersimpan.run(); },
            error -> {
                saveButton.setEnabled(true);
                StringBuilder pesan = new StringBuilder(String.valueOf(error.getMessage()));
                if (error instanceof ApiError api) {
                    api.getErrors().forEach((k, v) -> pesan.append("\n- ").append(k).append(": ").append(v));
                }
                JOptionPane.showMessageDialog(this, pesan.toString(), "Gagal Menyimpan", JOptionPane.ERROR_MESSAGE);
            }
        ).execute();
    }
}
