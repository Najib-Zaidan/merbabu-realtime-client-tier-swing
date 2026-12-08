import controller.MainController;
import view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            // FlatLaf dari dependensi Maven (jika tidak ada, dipakai tampilan bawaan Java)
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            System.out.println("FlatLaf tidak ditemukan, memakai tampilan bawaan.");
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            new MainController(frame);
            frame.setVisible(true);
        });
    }
}
