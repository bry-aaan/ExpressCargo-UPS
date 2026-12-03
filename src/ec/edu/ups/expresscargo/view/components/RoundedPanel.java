package ec.edu.ups.expresscargo.view.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import ec.edu.ups.expresscargo.util.UITheme;

public class RoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int cornerRadius;
    private final Color borderColor;

    public RoundedPanel(int cornerRadius, Color bgColor, Color borderColor) {
        super();
        this.cornerRadius = cornerRadius;
        this.borderColor = borderColor;
        setOpaque(false);
        setBackground(bgColor != null ? bgColor : UITheme.CARD_BG);
    }

    public RoundedPanel(LayoutManager layout, int cornerRadius, Color bgColor, Color borderColor) {
        super(layout);
        this.cornerRadius = cornerRadius;
        this.borderColor = borderColor;
        setOpaque(false);
        setBackground(bgColor != null ? bgColor : UITheme.CARD_BG);
    }

    public RoundedPanel(LayoutManager layout) {
        this(layout, 12, UITheme.CARD_BG, UITheme.BORDER_SOFT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
