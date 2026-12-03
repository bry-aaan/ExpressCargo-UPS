package ec.edu.ups.expresscargo.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.util.UITheme;

public class StepperPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private EstadoEnvio estadoActual;

    public StepperPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(620, 86));
    }

    public void setEstadoActual(EstadoEnvio estadoActual) {
        this.estadoActual = estadoActual;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        EstadoEnvio[] steps = EstadoEnvio.values();
        int count = steps.length;
        int w = getWidth();
        int marginX = 72;
        int usableW = Math.max(200, w - marginX * 2);
        int spacing = usableW / (count - 1);
        int cy = 32;
        int radius = 16;
        int currentOrder = estadoActual != null ? estadoActual.getOrden() : 0;

        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < count - 1; i++) {
            int x1 = marginX + i * spacing;
            int x2 = marginX + (i + 1) * spacing;
            boolean completed = currentOrder > steps[i].getOrden();
            g2.setColor(completed ? UITheme.SUCCESS_GREEN : UITheme.BORDER_COLOR);
            g2.drawLine(x1 + radius, cy, x2 - radius, cy);
        }

        for (int i = 0; i < count; i++) {
            EstadoEnvio step = steps[i];
            int cx = marginX + i * spacing;
            boolean done = currentOrder > step.getOrden();
            boolean active = currentOrder == step.getOrden();

            Color circleColor;
            if (done || (active && step == EstadoEnvio.ENTREGADO)) {
                circleColor = UITheme.SUCCESS_GREEN;
            } else if (active) {
                circleColor = UITheme.ACCENT_AMBER;
            } else {
                circleColor = new Color(226, 232, 240);
            }

            g2.setColor(circleColor);
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

            g2.setFont(UITheme.FONT_BOLD);
            String num = String.valueOf(step.getOrden());
            FontMetrics fmNum = g2.getFontMetrics();
            g2.setColor((done || active) ? Color.WHITE : UITheme.TEXT_MUTED);
            g2.drawString(num, cx - fmNum.stringWidth(num) / 2, cy + fmNum.getAscent() / 2 - 2);

            g2.setFont(active ? UITheme.FONT_BOLD : UITheme.FONT_SMALL);
            String label = step.getEtiqueta();
            FontMetrics fmLbl = g2.getFontMetrics();
            g2.setColor(active ? UITheme.NAVY_DARK : (done ? UITheme.SUCCESS_GREEN : UITheme.TEXT_MUTED));
            g2.drawString(label, cx - fmLbl.stringWidth(label) / 2, cy + radius + 22);
        }

        g2.dispose();
    }
}
