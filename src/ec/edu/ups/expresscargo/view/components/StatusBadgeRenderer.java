package ec.edu.ups.expresscargo.view.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import ec.edu.ups.expresscargo.util.UITheme;

public class StatusBadgeRenderer implements TableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        String text = value != null ? value.toString().trim() : "";
        String upper = text.toUpperCase();

        Color badgeBg;
        Color badgeFg;

        if (upper.contains("ENTREGADO") || "ACTIVO".equals(upper) || "ACTIVA".equals(upper)) {
            badgeBg = new Color(209, 250, 229);
            badgeFg = new Color(6, 95, 70);
        } else if (upper.contains("TRÁNSITO") || upper.contains("TRANSITO")) {
            badgeBg = new Color(254, 243, 199);
            badgeFg = new Color(146, 64, 14);
        } else if (upper.contains("DESTINO")) {
            badgeBg = new Color(224, 231, 255);
            badgeFg = new Color(55, 48, 163);
        } else if (upper.contains("RECIBIDO")) {
            badgeBg = new Color(219, 234, 254);
            badgeFg = new Color(30, 64, 175);
        } else if ("INACTIVO".equals(upper) || "INACTIVA".equals(upper)) {
            badgeBg = new Color(254, 226, 226);
            badgeFg = new Color(153, 27, 27);
        } else {
            badgeBg = new Color(241, 245, 249);
            badgeFg = UITheme.TEXT_SECONDARY;
        }

        Color rowBg = isSelected ? UITheme.ROW_SELECTED : (row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);

        JPanel container = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int padX = 8;
                int padY = 5;
                g2.setColor(badgeBg);
                g2.fillRoundRect(padX, padY, getWidth() - padX * 2, getHeight() - padY * 2, 12, 12);
                g2.dispose();
            }
        };
        container.setLayout(new java.awt.BorderLayout());
        container.setBackground(rowBg);

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(UITheme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        label.setForeground(badgeFg);
        container.add(label, java.awt.BorderLayout.CENTER);
        return container;
    }
}
