package ec.edu.ups.expresscargo.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import ec.edu.ups.expresscargo.util.UITheme;

public class LogoIconPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public LogoIconPanel(int size) {
        setOpaque(false);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int pad = Math.max(2, w / 12);

        g2.setColor(UITheme.ACCENT_GOLD);
        g2.fillRoundRect(pad, pad, w - pad * 2, h - pad * 2, w / 4, w / 4);

        int cx = w / 2;
        int cy = h / 2;
        int r = (int) (w * 0.28);

        Polygon topFace = new Polygon(
                new int[] { cx, cx + r, cx, cx - r },
                new int[] { cy - r, cy - r / 2, cy, cy - r / 2 },
                4);
        Polygon leftFace = new Polygon(
                new int[] { cx - r, cx, cx, cx - r },
                new int[] { cy - r / 2, cy, cy + r, cy + r / 2 },
                4);
        Polygon rightFace = new Polygon(
                new int[] { cx + r, cx, cx, cx + r },
                new int[] { cy - r / 2, cy, cy + r, cy + r / 2 },
                4);

        g2.setColor(Color.WHITE);
        g2.fillPolygon(topFace);
        g2.setColor(UITheme.NAVY_DARK);
        g2.fillPolygon(leftFace);
        g2.setColor(UITheme.PRIMARY_BLUE);
        g2.fillPolygon(rightFace);

        g2.setColor(UITheme.NAVY_DARK);
        g2.setStroke(new BasicStroke(Math.max(1.5f, w / 28f)));
        g2.drawPolygon(topFace);
        g2.drawPolygon(leftFace);
        g2.drawPolygon(rightFace);

        g2.dispose();
    }
}
