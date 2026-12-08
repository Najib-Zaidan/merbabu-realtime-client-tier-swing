
package com.merbabu.client.view;

import com.merbabu.client.view.components.AppColors;
import com.merbabu.client.view.components.Sidebar;
import com.merbabu.client.view.pages.DashboardPanel;
import com.merbabu.client.view.pages.AlatPanel;
import com.merbabu.client.view.pages.AlatPanel;
import com.merbabu.client.view.pages.PenyewaPanel;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel("Dashboard");

    private final Map<String, String> pageNames = new HashMap<>();

    public MainFrame() {
        setTitle("Merbabu Base Camp - Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 850);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        pageNames.put("dashboard", "Dashboard");
        pageNames.put("alat", "Data Alat");
        pageNames.put("penyewa", "Data Penyewa");
        pageNames.put("penyewaan", "Data Penyewaan");
        pageNames.put("pengembalian", "Pengembalian Alat");
        pageNames.put("ketersediaan", "Ketersediaan Alat");
        pageNames.put("pemeliharaan", "Pemeliharaan Alat");

        setLayout(new BorderLayout());

            // Background utama
        getContentPane().setBackground(AppColors.BACKGROUND);

        Sidebar sidebar = new Sidebar(this::showPage);

        add(sidebar, BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        addPages();

        showPage("dashboard");
    }

    private JPanel createMainArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(231, 235, 232)
            ),
            BorderFactory.createEmptyBorder(18, 30, 18, 30)
        ));

        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        pageTitle.setForeground(new Color(45, 55, 49));

        JLabel user = new JLabel("Petugas");
        user.setFont(new Font("SansSerif", Font.PLAIN, 12));
        user.setForeground(new Color(90, 100, 93));

        header.add(pageTitle, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        contentPanel.setBackground(new Color(247, 249, 247));

        panel.add(header, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void addPages() {
    contentPanel.add(
        new DashboardPanel(),
        "dashboard"
    );

    contentPanel.add(
        new AlatPanel(),
        "alat"
    );

    contentPanel.add(
        new PenyewaPanel(),
        "penyewa"
    );

    for (Map.Entry<String, String> entry : pageNames.entrySet()) {
        String key = entry.getKey();

        if (!key.equals("dashboard")
                && !key.equals("alat")
                && !key.equals("penyewa")) {

            contentPanel.add(
                createPlaceholder(entry.getValue()),
                key
            );
        }
    }
}

    private JPanel createPlaceholder(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(247, 249, 247));

        JLabel label = new JLabel(
            title + " - Halaman sedang dikembangkan"
        );

        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        label.setForeground(new Color(110, 120, 113));

        panel.add(label);

        return panel;
    }

    private void showPage(String page) {
        cardLayout.show(contentPanel, page);

        String title = pageNames.get(page);

        if (title != null) {
            pageTitle.setText(title);
        }
    }
}
