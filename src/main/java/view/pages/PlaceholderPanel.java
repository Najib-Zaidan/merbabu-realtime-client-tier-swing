package view.pages;

import view.components.AppColors;

import javax.swing.*;
import java.awt.*;

/** Halaman sementara untuk menu yang belum dikerjakan. */
public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String title) {
        super(new GridBagLayout());
        setBackground(AppColors.BACKGROUND);

        JLabel label = new JLabel(title + " - Halaman sedang dikembangkan");
        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        label.setForeground(AppColors.TEXT_SECONDARY);
        add(label);
    }
}
