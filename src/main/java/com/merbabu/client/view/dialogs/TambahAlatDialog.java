
package com.merbabu.client.view.dialogs;

import com.merbabu.client.view.components.AppColors;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

public class TambahAlatDialog extends JDialog {

    private final JTextField kodeField = new JTextField();
    private final JTextField namaField = new JTextField();
    private final JTextField merekField = new JTextField();
    private final JTextArea spesifikasiArea = new JTextArea(3, 20);
    private final JSpinner jumlahSpinner =
            new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JTextField satuanField = new JTextField("unit");
    private final JTextField fotoField = new JTextField();

    private final JComboBox<String> kategoriCombo =
            new JComboBox<>(new String[]{
                    "Pilih kategori",
                    "Tenda",
                    "Carrier",
                    "Peralatan Masak",
                    "Penerangan",
                    "Keselamatan"
            });

    private final JComboBox<String> statusCombo =
            new JComboBox<>(new String[]{"aktif", "nonaktif"});

    private final Consumer<Object[]> onSave;

    public TambahAlatDialog(
            Window owner,
            Consumer<Object[]> onSave
    ) {
        this(owner, null, onSave);
    }

    public TambahAlatDialog(
            Window owner,
            Object[] initialData,
            Consumer<Object[]> onSave
    ) {
        super(
                owner,
                initialData == null ? "Tambah Alat" : "Edit Alat",
                ModalityType.APPLICATION_MODAL
        );

        this.onSave = onSave;

        if (initialData != null) {
            loadData(initialData);
        }

        setSize(520, 680);
        setResizable(false);
        setLocationRelativeTo(owner);
        setContentPane(createContent());
    }

    private void loadData(Object[] data) {
        kodeField.setText(String.valueOf(data[0]));
        namaField.setText(String.valueOf(data[1]));
        kategoriCombo.setSelectedItem(String.valueOf(data[2]));
        merekField.setText(String.valueOf(data[3]));
        jumlahSpinner.setValue(Integer.parseInt(String.valueOf(data[4])));
        satuanField.setText(String.valueOf(data[5]));
        statusCombo.setSelectedItem(String.valueOf(data[6]));
    }

    private JPanel createContent() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(AppColors.BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel(
                getTitle().equals("Edit Alat")
                        ? "Edit Data Alat"
                        : "Tambah Data Alat"
        );
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(AppColors.TEXT_PRIMARY);

        JLabel subtitle = new JLabel(
                "Lengkapi informasi alat yang akan didaftarkan."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(AppColors.TEXT_SECONDARY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        addField(fields, "Kategori Alat", kategoriCombo, 0);
        addField(fields, "Kode Alat", kodeField, 1);
        addField(fields, "Nama Alat", namaField, 2);
        addField(fields, "Merek", merekField, 3);

        spesifikasiArea.setLineWrap(true);
        spesifikasiArea.setWrapStyleWord(true);

        JScrollPane spesifikasiScroll =
                new JScrollPane(spesifikasiArea);
        spesifikasiScroll.setPreferredSize(new Dimension(200, 75));

        addField(fields, "Spesifikasi", spesifikasiScroll, 4);
        addField(fields, "Jumlah Total", jumlahSpinner, 5);
        addField(fields, "Satuan", satuanField, 6);
        addField(fields, "Foto Alat (Path)", fotoField, 7);
        addField(fields, "Status Data", statusCombo, 8);

        JButton cancelButton = createButton(
                "Batal", AppColors.WHITE, AppColors.TEXT_PRIMARY
        );

        JButton saveButton = createButton(
                "Simpan", AppColors.FOREST_GREEN, AppColors.WHITE
        );

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> saveData());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(cancelButton);
        actions.add(saveButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(fields, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent input,
            int row
    ) {
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = row * 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldLabel.setForeground(AppColors.TEXT_PRIMARY);

        panel.add(fieldLabel, gbc);

        gbc.gridy = (row * 2) + 1;
        gbc.insets = new Insets(0, 0, 8, 0);

        input.setFont(new Font("SansSerif", Font.PLAIN, 13));
        input.setPreferredSize(new Dimension(200, 36));

        panel.add(input, gbc);
    }

    private JButton createButton(
            String text,
            Color background,
            Color foreground
    ) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER),
                new EmptyBorder(9, 18, 9, 18)
        ));

        return button;
    }

    private void saveData() {
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        String satuan = satuanField.getText().trim();

        if (kategoriCombo.getSelectedIndex() == 0
                || kode.isEmpty()
                || nama.isEmpty()
                || satuan.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Kategori, kode, nama, dan satuan wajib diisi.",
                    "Validasi Data",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Object[] rowData = {
                kode,
                nama,
                kategoriCombo.getSelectedItem(),
                merekField.getText().trim(),
                jumlahSpinner.getValue(),
                satuan,
                statusCombo.getSelectedItem()
        };

        onSave.accept(rowData);
        dispose();
    }
}
