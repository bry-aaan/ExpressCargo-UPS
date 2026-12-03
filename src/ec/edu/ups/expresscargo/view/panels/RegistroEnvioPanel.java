package ec.edu.ups.expresscargo.view.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.EnvioController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.CalculoTarifa;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.util.DateTimeUtil;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.GuiaComprobanteDialog;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class RegistroEnvioPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final EnvioController controller;
    private final Frame ownerFrame;

    private final JComboBox<Cliente> cmbRemitente = UITheme.createComboBox();
    private final JComboBox<Cliente> cmbDestinatario = UITheme.createComboBox();
    private final JComboBox<Sucursal> cmbOrigen = UITheme.createComboBox();
    private final JComboBox<Sucursal> cmbDestino = UITheme.createComboBox();
    private final JTextArea txtDescripcion = UITheme.createTextArea(3, 20);
    private final JTextField txtPeso = UITheme.createTextField(12);

    private final JLabel lblRutaDetectada = new JLabel("-");
    private final JLabel lblTarifaBase = new JLabel("$0.00");
    private final JLabel lblPrecioKg = new JLabel("$0.00");
    private final JLabel lblCostoPeso = new JLabel("$0.00");
    private final JLabel lblCostoTotal = new JLabel("$0.00");
    private final JLabel lblEstadoCalculo = new JLabel("Ingrese el peso y presione 'Calcular Costo'.");

    private final DefaultTableModel tableModel;

    public RegistroEnvioPanel(EnvioController controller, Frame ownerFrame) {
        this.controller = controller;
        this.ownerFrame = ownerFrame;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        add(UITheme.createPageHeader(
                "Registro de Envíos y Generación de Guías",
                "Registre nuevas encomiendas con cálculo tarifario centralizado y número de guía único persistente"),
                BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        formCard.setPreferredSize(new Dimension(430, 560));

        JLabel lblForm = new JLabel("Datos de la Encomienda");
        lblForm.setFont(UITheme.FONT_SECTION);
        lblForm.setForeground(UITheme.NAVY_DARK);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int r = 0;
        addField(fields, gbc, r++, "Remitente:", cmbRemitente);
        addField(fields, gbc, r++, "Destinatario:", cmbDestinatario);
        addField(fields, gbc, r++, "Sucursal de origen:", cmbOrigen);
        addField(fields, gbc, r++, "Sucursal de destino:", cmbDestino);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        fields.add(UITheme.createFormLabel("Descripción del paquete:"), gbc);
        gbc.gridy = r * 2 + 1;
        JScrollPane descScroll = new JScrollPane(txtDescripcion);
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        descScroll.setPreferredSize(new Dimension(360, 64));
        fields.add(descScroll, gbc);
        r++;

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        fields.add(UITheme.createFormLabel("Peso del paquete (kg):"), gbc);
        gbc.gridy = r * 2 + 1;
        JPanel pesoRow = new JPanel(new BorderLayout(8, 0));
        pesoRow.setOpaque(false);
        StyledButton btnCalcular = new StyledButton("Calcular Costo", StyledButton.Variant.SECONDARY);
        btnCalcular.addActionListener(e -> calcularCostoPreview());
        pesoRow.add(txtPeso, BorderLayout.CENTER);
        pesoRow.add(btnCalcular, BorderLayout.EAST);
        fields.add(pesoRow, gbc);
        r++;

        JPanel calcBox = new JPanel(new BorderLayout(0, 6));
        calcBox.setBackground(UITheme.INFO_BG);
        calcBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.INFO_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JPanel calcGrid = new JPanel(new GridLayout(5, 2, 6, 3));
        calcGrid.setOpaque(false);
        calcGrid.add(createMutedLabel("Ruta aplicada:"));
        calcGrid.add(lblRutaDetectada);
        calcGrid.add(createMutedLabel("Tarifa base:"));
        calcGrid.add(lblTarifaBase);
        calcGrid.add(createMutedLabel("Precio por kg:"));
        calcGrid.add(lblPrecioKg);
        calcGrid.add(createMutedLabel("Subtotal por peso:"));
        calcGrid.add(lblCostoPeso);

        JLabel lblTotTitle = new JLabel("TOTAL ESTIMADO:");
        lblTotTitle.setFont(UITheme.FONT_SECTION);
        lblTotTitle.setForeground(UITheme.NAVY_DARK);
        lblCostoTotal.setFont(UITheme.FONT_SECTION.deriveFont(16f));
        lblCostoTotal.setForeground(UITheme.PRIMARY_BLUE);
        calcGrid.add(lblTotTitle);
        calcGrid.add(lblCostoTotal);

        lblEstadoCalculo.setFont(UITheme.FONT_SMALL);
        lblEstadoCalculo.setForeground(UITheme.TEXT_SECONDARY);

        calcBox.add(calcGrid, BorderLayout.CENTER);
        calcBox.add(lblEstadoCalculo, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        gbc.insets = new Insets(10, 2, 4, 2);
        fields.add(calcBox, gbc);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionRow.setOpaque(false);
        StyledButton btnLimpiar = new StyledButton("Limpiar", StyledButton.Variant.OUTLINE);
        StyledButton btnRegistrar = new StyledButton("Generar Guía y Guardar", StyledButton.Variant.ACCENT);
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRegistrar.addActionListener(e -> registrarEnvio());
        actionRow.add(btnLimpiar);
        actionRow.add(btnRegistrar);

        formCard.add(lblForm, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(actionRow, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel lblTable = new JLabel("Guías Emitidas");
        lblTable.setFont(UITheme.FONT_SECTION);
        lblTable.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Guía", "Fecha", "Remitente", "Destinatario", "Ruta", "Peso (kg)", "Total", "Estado" };
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.getColumnModel().getColumn(7).setPreferredWidth(115);

        tableCard.add(lblTable, BorderLayout.NORTH);
        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.WEST);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int idx, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = idx * 2;
        panel.add(UITheme.createFormLabel(label), gbc);
        gbc.gridy = idx * 2 + 1;
        panel.add(comp, gbc);
    }

    private JLabel createMutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }

    private void calcularCostoPreview() {
        Sucursal origen = (Sucursal) cmbOrigen.getSelectedItem();
        Sucursal destino = (Sucursal) cmbDestino.getSelectedItem();
        if (origen == null || destino == null) {
            lblEstadoCalculo.setForeground(UITheme.DANGER_RED);
            lblEstadoCalculo.setText("Seleccione sucursal de origen y destino.");
            return;
        }
        try {
            CalculoTarifa c = controller.calcularCosto(origen.getCodigo(), destino.getCodigo(), txtPeso.getText());
            lblRutaDetectada.setText(c.getRuta().getCodigo());
            lblTarifaBase.setText("$" + c.getTarifaBase().toPlainString());
            lblPrecioKg.setText("$" + c.getPrecioPorKg().toPlainString());
            lblCostoPeso.setText("$" + c.getCostoPorPeso().toPlainString());
            lblCostoTotal.setText("$" + c.getCostoTotal().toPlainString());
            lblEstadoCalculo.setForeground(UITheme.SUCCESS_GREEN);
            lblEstadoCalculo.setText("Tarifa calculada correctamente (" + c.getTarifa().getCodigo() + ").");
        } catch (ExpressCargoException ex) {
            resetCalculoLabels();
            lblEstadoCalculo.setForeground(UITheme.DANGER_RED);
            lblEstadoCalculo.setText("<html>" + ex.getMessage() + "</html>");
        }
    }

    private void registrarEnvio() {
        Cliente remitente = (Cliente) cmbRemitente.getSelectedItem();
        Cliente destinatario = (Cliente) cmbDestinatario.getSelectedItem();
        Sucursal origen = (Sucursal) cmbOrigen.getSelectedItem();
        Sucursal destino = (Sucursal) cmbDestino.getSelectedItem();

        if (remitente == null || destinatario == null) {
            UITheme.showError(this, "Clientes requeridos", "Debe seleccionar un remitente y un destinatario válidos.");
            return;
        }
        if (origen == null || destino == null) {
            UITheme.showError(this, "Sucursales requeridas", "Debe seleccionar una sucursal de origen y una de destino.");
            return;
        }

        try {
            Envio envio = controller.registrarEnvio(
                    remitente.getIdentificacion(),
                    destinatario.getIdentificacion(),
                    origen.getCodigo(),
                    destino.getCodigo(),
                    txtDescripcion.getText(),
                    txtPeso.getText());

            refreshData();
            GuiaComprobanteDialog dialog = new GuiaComprobanteDialog(
                    ownerFrame,
                    envio,
                    controller.resolverNombreCliente(envio.getCedulaRemitente()),
                    controller.resolverNombreCliente(envio.getCedulaDestinatario()),
                    controller.resolverNombreSucursal(envio.getCodigoSucursalOrigen()),
                    controller.resolverNombreSucursal(envio.getCodigoSucursalDestino()));
            dialog.setVisible(true);
            limpiarFormulario();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "No se pudo registrar el envío", ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtDescripcion.setText("");
        txtPeso.setText("");
        resetCalculoLabels();
        lblEstadoCalculo.setForeground(UITheme.TEXT_SECONDARY);
        lblEstadoCalculo.setText("Ingrese el peso y presione 'Calcular Costo'.");
    }

    private void resetCalculoLabels() {
        lblRutaDetectada.setText("-");
        lblTarifaBase.setText("$0.00");
        lblPrecioKg.setText("$0.00");
        lblCostoPeso.setText("$0.00");
        lblCostoTotal.setText("$0.00");
    }

    @Override
    public void refreshData() {
        try {
            List<Cliente> clientes = controller.listarClientesActivos();
            cmbRemitente.removeAllItems();
            cmbDestinatario.removeAllItems();
            for (Cliente c : clientes) {
                cmbRemitente.addItem(c);
                cmbDestinatario.addItem(c);
            }
            if (cmbDestinatario.getItemCount() > 1) {
                cmbDestinatario.setSelectedIndex(1);
            }

            List<Sucursal> sucursales = controller.listarSucursalesActivas();
            cmbOrigen.removeAllItems();
            cmbDestino.removeAllItems();
            for (Sucursal s : sucursales) {
                cmbOrigen.addItem(s);
                cmbDestino.addItem(s);
            }
            if (cmbDestino.getItemCount() > 1) {
                cmbDestino.setSelectedIndex(1);
            }

            tableModel.setRowCount(0);
            for (Envio e : controller.listarEnvios()) {
                tableModel.addRow(new Object[] {
                        e.getNumeroGuia(),
                        DateTimeUtil.formatDisplay(e.getFechaRegistro()),
                        controller.resolverNombreCliente(e.getCedulaRemitente()),
                        controller.resolverNombreCliente(e.getCedulaDestinatario()),
                        e.getCodigoRuta(),
                        String.format("%.2f", e.getPesoKg()),
                        "$" + e.getCostoTotal().toPlainString(),
                        e.getEstadoActual().getEtiqueta()
                });
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar datos de envíos", ex.getMessage());
        }
    }
}
