package ec.edu.ups.expresscargo.view.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

import ec.edu.ups.expresscargo.util.UITheme;

public class StyledButton extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Variant {
        PRIMARY,
        ACCENT,
        SUCCESS,
        DANGER,
        SECONDARY,
        OUTLINE
    }

    private Color normalBg;
    private Color hoverBg;
    private Color textColor;
    private Color outlineColor;
    private boolean hovered;

    public StyledButton(String text, Variant variant) {
        super(text);
        applyVariant(variant);
        setFont(UITheme.FONT_BOLD);
        setForeground(textColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 16, 8, 16));
        setPreferredSize(new Dimension(Math.max(110, getPreferredSize().width + 12), 36));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    private void applyVariant(Variant variant) {
        switch (variant) {
            case ACCENT:
                normalBg = UITheme.ACCENT_AMBER;
                hoverBg = UITheme.ACCENT_AMBER_HOVER;
                textColor = Color.WHITE;
                outlineColor = null;
                break;
            case SUCCESS:
                normalBg = UITheme.SUCCESS_GREEN;
                hoverBg = UITheme.SUCCESS_GREEN_HOVER;
                textColor = Color.WHITE;
                outlineColor = null;
                break;
            case DANGER:
                normalBg = UITheme.DANGER_RED;
                hoverBg = UITheme.DANGER_RED_HOVER;
                textColor = Color.WHITE;
                outlineColor = null;
                break;
            case SECONDARY:
                normalBg = UITheme.NEUTRAL_SLATE;
                hoverBg = UITheme.NEUTRAL_SLATE_HOVER;
                textColor = Color.WHITE;
                outlineColor = null;
                break;
            case OUTLINE:
                normalBg = Color.WHITE;
                hoverBg = new Color(241, 245, 249);
                textColor = UITheme.NAVY_DARK;
                outlineColor = UITheme.BORDER_COLOR;
                break;
            case PRIMARY:
            default:
                normalBg = UITheme.PRIMARY_BLUE;
                hoverBg = UITheme.PRIMARY_BLUE_HOVER;
                textColor = Color.WHITE;
                outlineColor = null;
                break;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fill = !isEnabled() ? new Color(203, 213, 225) : (hovered ? hoverBg : normalBg);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        if (outlineColor != null) {
            g2.setColor(outlineColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        }
        g2.dispose();
        setForeground(!isEnabled() ? UITheme.TEXT_MUTED : textColor);
        super.paintComponent(g);
    }
}
