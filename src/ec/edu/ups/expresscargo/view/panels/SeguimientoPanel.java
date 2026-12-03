package ec.edu.ups.expresscargo.view.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.SeguimientoController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.MovimientoEnvio;
import ec.edu.ups.expresscargo.util.DateTimeUtil;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StepperPanel;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class SeguimientoPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final SeguimientoController controller;
    private final JTextField txtGuia = UITheme.createTextField(18);
    private final JComboBox<String> cmbGuiasRapidas = UITheme.createComboBox();
    private final StepperPanel stepperPanel = new StepperPanel();

    private final JLabel lblGuia = new JLabel("-");
    private final JLabel lblEstado = new JLabel("-");
    private final JLabel lblFecha = new JLabel("-");
    private final JLabel lblRemitente = new JLabel("-");
    private final JLabel lblDestinatario = new JLabel("-");
    private final JLabel lblOrigen = new JLabel("-");
    private final JLabel lblDestino = new JLabel("-");
    private final JLabel lblPeso = new JLabel("-");
    private final JLabel lblTarifa = new JLabel("-");
    private final JLabel lblDescripcion = new JLabel("-");

    private final DefaultTableModel historialModel;

    public SeguimientoPanel(SeguimientoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UITheme.createPageHeader(
                "Seguimiento de Envíos",
                "Consulte en tiempo real el estado actual y la trazabilidad completa de cualquier guía"),
                BorderLayout.NORTH);

        RoundedPanel searchCard = new RoundedPanel(new BorderLayout(12, 0));
        searchCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel leftSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftSearch.setOpaque(false);
        JLabel lblPrompt = UITheme.createFormLabel("Número de Guía:");
        txtGuia.setFont(UITheme.FONT_MONO);
        StyledButton btnConsultar = new StyledButton("Consultar Guía", StyledButton.Variant.PRIMARY);
        btnConsultar.addActionListener(e -> consultarGuia(txtGuia.getText()));
        txtGuia.addActionListener(e -> consultarGuia(txtGuia.getText()));

        leftSearch.add(lblPrompt);
        leftSearch.add(txtGuia);
        leftSearch.add(btnConsultar);

        JPanel rightQuick = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightQuick.setOpaque(false);
        cmbGuiasRapidas.setPreferredSize(new Dimension(190, 34));
        StyledButton btnVerSel = new StyledButton("Ver Seleccionada", StyledButton.Variant.OUTLINE);
        btnVerSel.addActionListener(e -> {
            Object sel = cmbGuiasRapidas.getSelectedItem();
            if (sel != null) {
                txtGuia.setText(sel.toString());
                consultarGuia(sel.toString());
            }
        });
        rightQuick.add(new JLabel("Acceso rápido:"));
        rightQuick.add(cmbGuiasRapidas);
        rightQuick.add(btnVerSel);

        searchCard.add(leftSearch, BorderLayout.WEST);
        searchCard.add(rightQuick, BorderLayout.EAST);
        top.add(searchCard, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        RoundedPanel detailCard = new RoundedPanel(new BorderLayout(0, 10));
        detailCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel stepperWrapper = new JPanel(new BorderLayout());
        stepperWrapper.setOpaque(false);
        stepperWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SOFT));
        stepperWrapper.add(stepperPanel, BorderLayout.CENTER);

        JPanel infoGrid = new JPanel(new GridLayout(5, 4, 12, 8));
        infoGrid.setOpaque(false);
        infoGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        lblGuia.setFont(UITheme.FONT_MONO);
        lblGuia.setForeground(UITheme.PRIMARY_BLUE);
        lblEstado.setFont(UITheme.FONT_BOLD);
        lblTarifa.setFont(UITheme.FONT_BOLD);
        lblTarifa.setForeground(UITheme.SUCCESS_GREEN);

        addDetailPair(infoGrid, "Número de Guía:", lblGuia);
        addDetailPair(infoGrid, "Estado Actual:", lblEstado);
        addDetailPair(infoGrid, "Fecha de Registro:", lblFecha);
        addDetailPair(infoGrid, "Peso del Paquete:", lblPeso);
        addDetailPair(infoGrid, "Remitente:", lblRemitente);
        addDetailPair(infoGrid, "Destinatario:", lblDestinatario);
        addDetailPair(infoGrid, "Sucursal Origen:", lblOrigen);
        addDetailPair(infoGrid, "Sucursal Destino:", lblDestino);
        addDetailPair(infoGrid, "Tarifa Total:", lblTarifa);
        addDetailPair(infoGrid, "Descripción:", lblDescripcion);

        detailCard.add(stepperWrapper, BorderLayout.NORTH);
        detailCard.add(infoGrid, BorderLayout.CENTER);

        RoundedPanel historyCard = new RoundedPanel(new BorderLayout(0, 10));
        historyCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel lblHist = new JLabel("Historial de Movimientos del Paquete");
        lblHist.setFont(UITheme.FONT_SECTION);
        lblHist.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Fecha y Hora", "Estado", "Usuario Responsable", "Observación" };
        historialModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable historyTable = new JTable(historialModel);
        UITheme.styleTable(historyTable);
        historyTable.getColumnModel().getColumn(1).setCellRenderer(new StatusBadgeRenderer());
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(420);

        historyCard.add(lblHist, BorderLayout.NORTH);
        historyCard.add(UITheme.createStyledScrollPane(historyTable), BorderLayout.CENTER);

        center.add(detailCard, BorderLayout.NORTH);
        center.add(historyCard, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private void addDetailPair(JPanel grid, String title, JLabel valueLabel) {
        JLabel l = new JLabel(title);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_MUTED);
        grid.add(l);
        grid.add(valueLabel);
    }

    private void consultarGuia(String numeroGuia) {
        if (numeroGuia == null || numeroGuia.trim().isEmpty()) {
            UITheme.showWarning(this, "Guía requerida", "Ingrese un número de guía para consultar.");
            return;
        }
        try {
            Optional<Envio> found = controller.consultarPorGuia(numeroGuia);
            if (!found.isPresent()) {
                limpiarDetalle();
                UITheme.showWarning(this, "Guía no encontrada",
                        "No existe ningún envío registrado con el número de guía: " + numeroGuia.trim().toUpperCase());
                return;
            }
            mostrarEnvio(found.get());
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error en seguimiento", ex.getMessage());
        }
    }

    private void mostrarEnvio(Envio e) {
        stepperPanel.setEstadoActual(e.getEstadoActual());
        lblGuia.setText(e.getNumeroGuia());
        lblEstado.setText(e.getEstadoActual().getEtiqueta());
        lblFecha.setText(DateTimeUtil.formatDisplay(e.getFechaRegistro()));
        lblRemitente.setText(controller.resolverCliente(e.getCedulaRemitente()));
        lblDestinatario.setText(controller.resolverCliente(e.getCedulaDestinatario()));
        lblOrigen.setText(controller.resolverSucursal(e.getCodigoSucursalOrigen()));
        lblDestino.setText(controller.resolverSucursal(e.getCodigoSucursalDestino()));
        lblPeso.setText(String.format("%.2f kg", e.getPesoKg()));
        lblTarifa.setText("$" + e.getCostoTotal().toPlainString()
                + " (Base $" + e.getTarifaBaseAplicada().toPlainString()
                + " + $" + e.getPrecioPorKgAplicado().toPlainString() + "/kg)");
        lblDescripcion.setText(e.getDescripcionPaquete());

        historialModel.setRowCount(0);
        for (MovimientoEnvio m : e.getHistorial()) {
            historialModel.addRow(new Object[] {
                    DateTimeUtil.formatDisplay(m.getFechaHora()),
                    m.getEstado().getEtiqueta(),
                    m.getUsuarioResponsable(),
                    m.getObservacion()
            });
        }
    }

    private void limpiarDetalle() {
        stepperPanel.setEstadoActual(null);
        lblGuia.setText("-");
        lblEstado.setText("-");
        lblFecha.setText("-");
        lblRemitente.setText("-");
        lblDestinatario.setText("-");
        lblOrigen.setText("-");
        lblDestino.setText("-");
        lblPeso.setText("-");
        lblTarifa.setText("-");
        lblDescripcion.setText("-");
        historialModel.setRowCount(0);
    }

    @Override
    public void refreshData() {
        try {
            String previous = txtGuia.getText().trim();
            List<Envio> envios = controller.listarTodosEnvios();
            cmbGuiasRapidas.removeAllItems();
            for (Envio e : envios) {
                cmbGuiasRapidas.addItem(e.getNumeroGuia());
            }
            if (!previous.isEmpty()) {
                Optional<Envio> updated = controller.consultarPorGuia(previous);
                if (updated.isPresent()) {
                    mostrarEnvio(updated.get());
                    return;
                }
            }
            if (!envios.isEmpty()) {
                Envio latest = envios.get(0);
                txtGuia.setText(latest.getNumeroGuia());
                mostrarEnvio(latest);
            } else {
                limpiarDetalle();
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar guías", ex.getMessage());
        }
    }
}
