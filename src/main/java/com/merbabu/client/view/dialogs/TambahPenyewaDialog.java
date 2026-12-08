
package com.merbabu.client.view.dialogs;

import com.merbabu.client.view.components.AppColors;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

public class TambahPenyewaDialog extends JDialog {

    private final JTextField namaField = new JTextField();
    private final JTextField identitasField = new JTextField();
    private final JTextField teleponField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextArea alamatArea = new JTextArea(4, 20);

    private final Consumer<Object[]> onSave;

    public TambahPenyewaDialog(
            Window owner,
            Consumer<Object[]> onSave
    ) {
        this(owner, null, onSave);
    }

    public TambahPenyewaDialog(
            Window owner,
            Object[] initialData,
            Consumer<Object[]> onSave
    ) {
        super(
                owner,
                initialData == null ? "Tambah Penyewa" : "Edit Penyewa",
                ModalityType.APPLICATION_MODAL
        );

        this.onSave = onSave;

        if (initialData != null) {
            loadData(initialData);
        }

        setSize(500, 570);
        setResizable(false);
        setLocationRelativeTo(owner);
        setContentPane(createContent());
    }

    private void loadData(Object[] data) {
        namaField.setText(String.valueOf(data[1]));
        identitasField.setText(String.valueOf(data[2]));
        teleponField.setText(String.valueOf(data[3]));
        emailField.setText(String.valueOf(data[4]));
        alamatArea.setText(String.valueOf(data[5]));
    }

    private JPanel createContent() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(AppColors.BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel(
                getTitle().equals("Edit Penyewa")
                        ? "Edit Data Penyewa"
                        : "Tambah Data Penyewa"
        );
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(AppColors.TEXT_PRIMARY);

        JLabel subtitle = new JLabel(
                "Lengkapi informasi identitas penyewa."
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

        alamatArea.setLineWrap(true);
        alamatArea.setWrapStyleWord(true);

        JScrollPane alamatScroll = new JScrollPane(alamatArea);
        alamatScroll.setPreferredSize(new Dimension(200, 85));

        addField(fields, "Nama Penyewa *", namaField, 0);
        addField(fields, "Nomor Identitas", identitasField, 1);
        addField(fields, "Nomor Telepon *", teleponField, 2);
        addField(fields, "Email", emailField, 3);
        addField(fields, "Alamat", alamatScroll, 4);

        JButton cancelButton = createButton(
                "Batal",
                AppColors.WHITE,
                AppColors.TEXT_PRIMARY
        );

        JButton saveButton = createButton(
                "Simpan",
                AppColors.FOREST_GREEN,
                AppColors.WHITE
        );

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> saveData());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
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
        String nama = namaField.getText().trim();
        String telepon = teleponField.getText().trim();

        if (nama.isEmpty() || telepon.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama penyewa dan nomor telepon wajib diisi.",
                    "Validasi Data",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Object[] rowData = {
                nama,
                identitasField.getText().trim(),
                telepon,
                emailField.getText().trim(),
                alamatArea.getText().trim()
        };

        onSave.accept(rowData);
        dispose();
    }
}
