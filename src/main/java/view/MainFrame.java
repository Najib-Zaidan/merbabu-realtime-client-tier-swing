package view;

import view.components.AppColors;
import view.components.Sidebar;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Jendela utama: sidebar + area konten. Halaman didaftarkan oleh MainController
 * lewat addPage(), jadi frame ini tidak perlu tahu halaman apa saja yang ada.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final Map<String, String> pageNames = new HashMap<>();
    private Consumer<String> onPageShown = key -> { };

    public MainFrame() {
        setTitle("Merbabu Base Camp - Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 850);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BACKGROUND);

        add(new Sidebar(this::showPage), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);
    }

    private JPanel createMainArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AppColors.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BORDER),
            BorderFactory.createEmptyBorder(18, 30, 18, 30)
        ));

        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        pageTitle.setForeground(AppColors.TEXT_PRIMARY);

        JLabel user = new JLabel("Petugas");
        user.setFont(new Font("SansSerif", Font.PLAIN, 12));
        user.setForeground(AppColors.TEXT_SECONDARY);

        header.add(pageTitle, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        contentPanel.setBackground(AppColors.BACKGROUND);

        panel.add(header, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }

    /** Mendaftarkan satu halaman. key harus sama dengan key menu di Sidebar. */
    public void addPage(String key, String title, JPanel page) {
        pageNames.put(key, title);
        contentPanel.add(page, key);
    }

    /** Dipanggil setiap kali sebuah halaman ditampilkan (dipakai controller untuk memuat data). */
    public void setOnPageShown(Consumer<String> listener) {
        this.onPageShown = listener;
    }

    public void showPage(String key) {
        cardLayout.show(contentPanel, key);
        String title = pageNames.get(key);
        if (title != null) {
            pageTitle.setText(title);
        }
        onPageShown.accept(key);
    }
}
