package view.components;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.function.Function;

/**
 * Renderer sel tabel yang menampilkan teks sebagai lencana berwarna.
 * Warna ditentukan oleh fungsi: teks -> {warna latar, warna teks}.
 */
public class BadgeCellRenderer implements TableCellRenderer {

    private final Function<String, Color[]> warna;
    private final JPanel wadah = new JPanel(new GridBagLayout());
    private final Badge badge = new Badge();

    public BadgeCellRenderer(Function<String, Color[]> warna) {
        this.warna = warna;
        wadah.add(badge);
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                   boolean focus, int row, int col) {
        String teks = String.valueOf(value);
        wadah.setBackground(selected ? t.getSelectionBackground() : t.getBackground());
        Color[] c = warna.apply(teks);
        badge.setText(teks);
        badge.warna(c[0], c[1]);
        return wadah;
    }

    private static class Badge extends JLabel {
        private Color latar = Color.LIGHT_GRAY;

        Badge() {
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            setOpaque(false);
        }

        void warna(Color latar, Color teks) {
            this.latar = latar;
            setForeground(teks);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
