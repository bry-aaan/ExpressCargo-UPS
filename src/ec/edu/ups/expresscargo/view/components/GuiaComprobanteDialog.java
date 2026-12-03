package ec.edu.ups.expresscargo.view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.util.DateTimeUtil;
import ec.edu.ups.expresscargo.util.UITheme;

public class GuiaComprobanteDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public GuiaComprobanteDialog(Frame owner, Envio envio, String remitente,
            String destinatario, String origen, String destino) {
        super(owner, "Guía de Envío Generada - " + envio.getNumeroGuia(), true);
        setSize(560, 560);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        RoundedPanel ticket = new RoundedPanel(new BorderLayout(0, 12), 12, Color.WHITE, UITheme.BORDER_COLOR);
        ticket.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(new LogoIconPanel(44), BorderLayout.WEST);

        JPanel brandInfo = new JPanel(new GridLayout(2, 1));
        brandInfo.setOpaque(false);
        JLabel lblBrand = new JLabel("EXPRESSCARGO ECUADOR");
        lblBrand.setFont(UITheme.FONT_SECTION);
        lblBrand.setForeground(UITheme.NAVY_DARK);
        JLabel lblDoc = new JLabel("COMPROBANTE OFICIAL DE GUÍA DE ENCOMIENDA");
        lblDoc.setFont(UITheme.FONT_SMALL);
        lblDoc.setForeground(UITheme.TEXT_MUTED);
        brandInfo.add(lblBrand);
        brandInfo.add(lblDoc);
        header.add(brandInfo, BorderLayout.CENTER);

        JLabel lblGuia = new JLabel(envio.getNumeroGuia(), SwingConstants.RIGHT);
        lblGuia.setFont(UITheme.FONT_MONO.deriveFont(16f));
        lblGuia.setForeground(UITheme.PRIMARY_BLUE);
        header.add(lblGuia, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(new JSeparator());
        body.add(Box.createVerticalStrut(10));

        body.add(createRow("Fecha de emisión:", DateTimeUtil.formatDisplay(envio.getFechaRegistro())));
        body.add(createRow("Estado inicial:", envio.getEstadoActual().getEtiqueta()));
        body.add(createRow("Registrado por:", envio.getUsuarioRegistro()));
        body.add(Box.createVerticalStrut(8));
        body.add(new JSeparator());
        body.add(Box.createVerticalStrut(8));

        body.add(createRow("Remitente:", remitente));
        body.add(createRow("Destinatario:", destinatario));
        body.add(createRow("Sucursal Origen:", origen));
        body.add(createRow("Sucursal Destino:", destino));
        body.add(createRow("Ruta asignada:", envio.getCodigoRuta()));
        body.add(createRow("Contenido:", envio.getDescripcionPaquete()));
        body.add(Box.createVerticalStrut(8));
        body.add(new JSeparator());
        body.add(Box.createVerticalStrut(8));

        body.add(createRow("Peso registrado:", String.format("%.2f kg", envio.getPesoKg())));
        body.add(createRow("Tarifa base ruta:", "$" + envio.getTarifaBaseAplicada().toPlainString()));
        body.add(createRow("Precio por kg:", "$" + envio.getPrecioPorKgAplicado().toPlainString()));

        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(UITheme.INFO_BG);
        totalPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.INFO_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel lblTotalTitle = new JLabel("TOTAL A PAGAR");
        lblTotalTitle.setFont(UITheme.FONT_SECTION);
        lblTotalTitle.setForeground(UITheme.NAVY_DARK);
        JLabel lblTotalVal = new JLabel("$" + envio.getCostoTotal().toPlainString());
        lblTotalVal.setFont(UITheme.FONT_TITLE);
        lblTotalVal.setForeground(UITheme.PRIMARY_BLUE);
        totalPanel.add(lblTotalTitle, BorderLayout.WEST);
        totalPanel.add(lblTotalVal, BorderLayout.EAST);

        body.add(Box.createVerticalStrut(8));
        body.add(totalPanel);
        body.add(Box.createVerticalStrut(12));
        body.add(createBarcodeStrip(envio.getNumeroGuia()));

        ticket.add(header, BorderLayout.NORTH);
        ticket.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        StyledButton btnClose = new StyledButton("Aceptar y Cerrar", StyledButton.Variant.PRIMARY);
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose);

        root.add(ticket, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel createRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(UITheme.FONT_REGULAR);
        v.setForeground(UITheme.TEXT_PRIMARY);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    private JPanel createBarcodeStrip(String code) {
        JPanel strip = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.NAVY_DARK);
                int x = 24;
                int maxW = getWidth() - 24;
                int seed = Math.abs(code.hashCode());
                int i = 0;
                while (x < maxW) {
                    int barW = ((seed >> (i % 16)) & 1) == 0 ? 2 : 4;
                    int gap = ((code.charAt(i % code.length()) + i) % 3) + 2;
                    g2.fillRect(x, 4, barW, 30);
                    x += barW + gap;
                    i++;
                }
                g2.dispose();
            }
        };
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(460, 40));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return strip;
    }
}
