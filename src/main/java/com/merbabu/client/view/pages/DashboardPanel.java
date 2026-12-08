
package com.merbabu.client.view.pages;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private final Color green = new Color(35, 115, 78);
    private final Color dark = new Color(45, 55, 49);
    private final Color muted = new Color(125, 135, 128);

    public DashboardPanel() {
        setBackground(new Color(247, 249, 247));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createWelcome());
        content.add(Box.createVerticalStrut(25));
        content.add(createStatistics());
        content.add(Box.createVerticalStrut(28));
        content.add(createRecentTransactions());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(247, 249, 247));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createWelcome() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(dark);

        JLabel description = new JLabel(
            "Ringkasan aktivitas penyewaan alat camping."
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(muted);

        panel.add(title);
        panel.add(Box.createVerticalStrut(7));
        panel.add(description);

        return panel;
    }

    private JPanel createStatistics() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setOpaque(false);

        panel.add(createStatCard("Total Alat", "79", "Unit tersedia dalam inventaris"));
        panel.add(createStatCard("Data Penyewa", "5.002", "Total data penyewa"));
        panel.add(createStatCard("Penyewaan", "500.000", "Total data transaksi"));
        panel.add(createStatCard("Pemeliharaan", "0", "Alat dalam pemeliharaan"));

        return panel;
    }

    private JPanel createStatCard(
        String title, String value, String description
    ) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(231, 235, 232)),
            BorderFactory.createEmptyBorder(18, 17, 18, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        titleLabel.setForeground(muted);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        valueLabel.setForeground(green);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        descriptionLabel.setForeground(muted);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(descriptionLabel);

        return card;
    }

    private JPanel createRecentTransactions() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(231, 235, 232)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel title = new JLabel("Transaksi Terbaru");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(dark);

        String[] columns = {
            "ID Transaksi", "Nama Penyewa", "Tanggal Sewa", "Status"
        };

        Object[][] data = {
            {"TRX-0001", "Ahmad Fauzi", "08-12-2026", "Berlangsung"},
            {"TRX-0002", "Rizky Ramadhan", "08-12-2026", "Diajukan"},
            {"TRX-0003", "Dina Amelia", "07-12-2026", "Selesai"},
            {"TRX-0004", "Fajar Nugraha", "07-12-2026", "Berlangsung"}
        };

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(42);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(dark);
        table.setGridColor(new Color(238, 241, 239));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(231, 243, 235));
        table.setSelectionForeground(green);

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        table.getTableHeader().setBackground(new Color(247, 249, 247));
        table.getTableHeader().setForeground(muted);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(
            new Color(238, 241, 239)
        ));

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }
}
