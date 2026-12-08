
package com.merbabu.client.view.components;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class Sidebar extends JPanel {

    private final Consumer<String> onNavigate;
    private JButton activeButton;

    public Sidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;

        setPreferredSize(new Dimension(245, 0));
        setBackground(AppColors.DEEP_FOREST);
        setLayout(new BorderLayout());

        add(createBrand(), BorderLayout.NORTH);
        add(createNavigation(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createBrand() {
        JPanel panel = new JPanel();
        panel.setBackground(AppColors.DEEP_FOREST);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 24, 30, 20));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("MERBABU");
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        brand.setForeground(AppColors.WHITE);

        JLabel subtitle = new JLabel("BASE CAMP MANAGEMENT");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(new Color(190, 215, 199));

        panel.add(brand);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitle);

        return panel;
    }

    private JPanel createNavigation() {
        JPanel panel = new JPanel();
        panel.setBackground(AppColors.DEEP_FOREST);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        addMenu(panel, "Dashboard", "dashboard");
        addMenu(panel, "Data Alat", "alat");
        addMenu(panel, "Data Penyewa", "penyewa");
        addMenu(panel, "Data Penyewaan", "penyewaan");
        addMenu(panel, "Pengembalian Alat", "pengembalian");
        addMenu(panel, "Ketersediaan Alat", "ketersediaan");
        addMenu(panel, "Pemeliharaan Alat", "pemeliharaan");

        return panel;
    }

    private void addMenu(JPanel panel, String title, String page) {
        JButton button = new JButton(title);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(210, 45));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(new Color(215, 230, 220));
        button.setBackground(AppColors.DEEP_FOREST);
        button.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 10));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        button.addActionListener(e -> {
            setActiveButton(button);
            onNavigate.accept(page);
        });

        panel.add(button);
        panel.add(Box.createVerticalStrut(6));

        if (page.equals("dashboard")) {
            setActiveButton(button);
        }
    }

    private void setActiveButton(JButton button) {
        if (activeButton != null) {
            activeButton.setBackground(AppColors.DEEP_FOREST);
            activeButton.setForeground(new Color(215, 230, 220));
        }

        activeButton = button;
        activeButton.setBackground(AppColors.FOREST_GREEN);
        activeButton.setForeground(AppColors.WHITE);
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel();
        panel.setBackground(AppColors.DEEP_FOREST);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 24, 20));

        JLabel title = new JLabel("Merbabu Base Camp");
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(AppColors.WHITE);

        JLabel version = new JLabel("Desktop Application v1.0");
        version.setFont(new Font("SansSerif", Font.PLAIN, 10));
        version.setForeground(new Color(170, 195, 180));

        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        panel.add(version);

        return panel;
    }
}
