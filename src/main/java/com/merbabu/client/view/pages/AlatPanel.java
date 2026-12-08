
package com.merbabu.client.view.pages;

import com.merbabu.client.view.components.AppColors;
import com.merbabu.client.view.dialogs.TambahAlatDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class AlatPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;
    private JButton editButton;
    private JButton deleteButton;

    public AlatPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(AppColors.BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        add(createTopSection(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);
    }

    private JPanel createTopSection() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel title = new JLabel("Data Alat");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(AppColors.TEXT_PRIMARY);

        JLabel subtitle = new JLabel(
            "Kelola inventaris dan informasi perlengkapan pendakian."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(AppColors.TEXT_SECONDARY);

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton addButton = createButton(
        "+ Tambah Alat",
        AppColors.FOREST_GREEN
        );

        addButton.addActionListener(e -> {
            TambahAlatDialog dialog = new TambahAlatDialog(
                    SwingUtilities.getWindowAncestor(this),
                    rowData -> tableModel.addRow(rowData)
            );

            dialog.setVisible(true);
        });

        editButton = createButton("Edit", AppColors.DEEP_FOREST);
        deleteButton = createButton("Hapus", new Color(175, 75, 68));

        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        editButton.addActionListener(e -> editSelectedAlat());
        deleteButton.addActionListener(e -> deleteSelectedAlat());

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(createSummaryCard(), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSummaryCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppColors.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(16, 20, 16, 20)
        ));

        JLabel label = new JLabel("TOTAL JENIS ALAT");
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(AppColors.TEXT_SECONDARY);

        JLabel value = new JLabel("Memuat data...");
        value.setFont(new Font("SansSerif", Font.BOLD, 25));
        value.setForeground(AppColors.DEEP_FOREST);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(label);
        content.add(Box.createVerticalStrut(5));
        content.add(value);

        card.add(content, BorderLayout.WEST);

        return card;
    }

    private JPanel createTableSection() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(AppColors.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel tableTitle = new JLabel("Daftar Inventaris Alat");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        tableTitle.setForeground(AppColors.TEXT_PRIMARY);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(260, 36));
        searchField.putClientProperty(
            "JTextField.placeholderText",
            "Cari kode atau nama alat..."
        );

        toolbar.add(tableTitle, BorderLayout.WEST);
        toolbar.add(searchField, BorderLayout.EAST);

        String[] columns = {
            "Kode Alat",
            "Nama Alat",
            "Kategori",
            "Merek",
            "Jumlah",
            "Satuan",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(AppColors.TEXT_PRIMARY);
        table.setBackground(AppColors.WHITE);
        table.setSelectionBackground(AppColors.SAGE);
        table.setSelectionForeground(AppColors.TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setGridColor(AppColors.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );
        table.getTableHeader().setBackground(AppColors.SAGE);
        table.getTableHeader().setForeground(AppColors.DEEP_FOREST);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setBorder(
            BorderFactory.createEmptyBorder()
        );

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() != -1;

                editButton.setEnabled(selected);
                deleteButton.setEnabled(selected);
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppColors.BORDER));
        scrollPane.getViewport().setBackground(AppColors.WHITE);

        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {
                private void filter() {
                    String keyword = searchField.getText().trim();

                    if (keyword.isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(
                            RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword),
                                0, 1
                            )
                        );
                    }
                }

                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    filter();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    filter();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    filter();
                }
            }
        );

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(AppColors.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 16, 11, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        return button;
    }

    private void editSelectedAlat() {
    int selectedViewRow = table.getSelectedRow();

    if (selectedViewRow == -1) {
        return;
    }

    // Konversi indeks tabel tampilan ke indeks model.
    int modelRow = table.convertRowIndexToModel(selectedViewRow);

    Object[] currentData = new Object[tableModel.getColumnCount()];

    for (int i = 0; i < tableModel.getColumnCount(); i++) {
        currentData[i] = tableModel.getValueAt(modelRow, i);
    }

    TambahAlatDialog dialog = new TambahAlatDialog(
            SwingUtilities.getWindowAncestor(this),
            currentData,
            updatedData -> {
                for (int i = 0; i < updatedData.length; i++) {
                    tableModel.setValueAt(updatedData[i], modelRow, i);
                }
            }
    );

    dialog.setVisible(true);
    }

    private void deleteSelectedAlat() {
        int selectedViewRow = table.getSelectedRow();

        if (selectedViewRow == -1) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah lu yakin ingin menghapus data alat ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int modelRow = table.convertRowIndexToModel(selectedViewRow);
            tableModel.removeRow(modelRow);
        }
    }
}