package ec.edu.ups.expresscargo.view.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.DespachoController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.model.MovimientoEnvio;
import ec.edu.ups.expresscargo.util.DateTimeUtil;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class DespachoPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final DespachoController controller;
    private final JComboBox<String> cmbFiltro = UITheme.createComboBox();
    private final DefaultTableModel enviosModel;
    private final JTable enviosTable;

    private final JLabel lblGuiaSel = new JLabel("Seleccione un envío de la tabla");
    private final JLabel lblEstadoActual = new JLabel("-");
    private final JLabel lblSiguientePermitido = new JLabel("-");
    private final JComboBox<EstadoEnvio> cmbNuevoEstado = UITheme.createComboBox();
    private final JTextArea txtObservacion = UITheme.createTextArea(3, 22);
    private final DefaultTableModel movModel;

    private List<Envio> currentList = new ArrayList<>();
    private Envio envioSeleccionado;

    public DespachoPanel(DespachoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(UITheme.createPageHeader(
                "Despacho y Actualización de Estados",
                "Controle la secuencia obligatoria: RECIBIDO → EN TRÁNSITO → EN DESTINO → ENTREGADO"),
                BorderLayout.NORTH);
        top.add(UITheme.createInfoBanner(
                "<b>Regla logística estricta:</b> No se permite saltar etapas, retroceder estados ni modificar paquetes que ya estén en estado <b>ENTREGADO</b>. Cada movimiento registra fecha, hora y usuario responsable.",
                false),
                BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        RoundedPanel listCard = new RoundedPanel(new BorderLayout(0, 10));
        listCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel filterBar = new JPanel(new BorderLayout(10, 0));
        filterBar.setOpaque(false);
        JLabel lblList = new JLabel("Bandeja de Envíos");
        lblList.setFont(UITheme.FONT_SECTION);
        lblList.setForeground(UITheme.NAVY_DARK);

        JPanel filterControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterControls.setOpaque(false);
        cmbFiltro.addItem("Pendientes (Activos)");
        cmbFiltro.addItem("RECIBIDO");
        cmbFiltro.addItem("EN TRÁNSITO");
        cmbFiltro.addItem("EN DESTINO");
        cmbFiltro.addItem("Todos (incluye Entregados)");
        cmbFiltro.setPreferredSize(new Dimension(210, 32));
        cmbFiltro.addActionListener(e -> cargarListaFiltrada());

        filterControls.add(new JLabel("Mostrar:"));
        filterControls.add(cmbFiltro);

        filterBar.add(lblList, BorderLayout.WEST);
        filterBar.add(filterControls, BorderLayout.EAST);

        String[] cols = { "Guía", "Fecha", "Origen", "Destino", "Destinatario", "Estado" };
        enviosModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        enviosTable = new JTable(enviosModel);
        UITheme.styleTable(enviosTable);
        enviosTable.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());
        enviosTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        enviosTable.getColumnModel().getColumn(5).setPreferredWidth(115);
        enviosTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarEnvio();
            }
        });

        listCard.add(filterBar, BorderLayout.NORTH);
        listCard.add(UITheme.createStyledScrollPane(enviosTable), BorderLayout.CENTER);

        JPanel rightCol = new JPanel(new BorderLayout(0, 12));
        rightCol.setOpaque(false);
        rightCol.setPreferredSize(new Dimension(410, 520));

        RoundedPanel actionCard = new RoundedPanel(new BorderLayout(0, 10));
        actionCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel lblActionTitle = new JLabel("Registrar Movimiento de Estado");
        lblActionTitle.setFont(UITheme.FONT_SECTION);
        lblActionTitle.setForeground(UITheme.NAVY_DARK);

        for (EstadoEnvio estado : EstadoEnvio.values()) {
            cmbNuevoEstado.addItem(estado);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        lblGuiaSel.setFont(UITheme.FONT_MONO);
        lblGuiaSel.setForeground(UITheme.PRIMARY_BLUE);
        lblEstadoActual.setFont(UITheme.FONT_BOLD);
        lblSiguientePermitido.setFont(UITheme.FONT_BOLD);
        lblSiguientePermitido.setForeground(UITheme.SUCCESS_GREEN);

        int r = 0;
        addFormPair(form, gbc, r++, "Guía seleccionada:", lblGuiaSel);
        addFormPair(form, gbc, r++, "Estado actual:", lblEstadoActual);
        addFormPair(form, gbc, r++, "Siguiente estado válido:", lblSiguientePermitido);
        addFormPair(form, gbc, r++, "Nuevo estado a aplicar:", cmbNuevoEstado);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        form.add(UITheme.createFormLabel("Observación del movimiento (opcional):"), gbc);
        gbc.gridy = r * 2 + 1;
        JScrollPane obsScroll = new JScrollPane(txtObservacion);
        obsScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        obsScroll.setPreferredSize(new Dimension(350, 62));
        form.add(obsScroll, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnPanel.setOpaque(false);
        StyledButton btnActualizar = new StyledButton("Registrar Cambio de Estado", StyledButton.Variant.SUCCESS);
        btnActualizar.addActionListener(e -> ejecutarActualizacion());
        btnPanel.add(btnActualizar);

        actionCard.add(lblActionTitle, BorderLayout.NORTH);
        actionCard.add(form, BorderLayout.CENTER);
        actionCard.add(btnPanel, BorderLayout.SOUTH);

        RoundedPanel histCard = new RoundedPanel(new BorderLayout(0, 8));
        histCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel lblHist = new JLabel("Movimientos de la Guía");
        lblHist.setFont(UITheme.FONT_BOLD);
        lblHist.setForeground(UITheme.NAVY_DARK);

        String[] movCols = { "Fecha/Hora", "Estado", "Usuario" };
        movModel = new DefaultTableModel(movCols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable movTable = new JTable(movModel);
        UITheme.styleTable(movTable);
        movTable.getColumnModel().getColumn(1).setCellRenderer(new StatusBadgeRenderer());

        histCard.add(lblHist, BorderLayout.NORTH);
        histCard.add(UITheme.createStyledScrollPane(movTable), BorderLayout.CENTER);

        rightCol.add(actionCard, BorderLayout.NORTH);
        rightCol.add(histCard, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(listCard, BorderLayout.CENTER);
        body.add(rightCol, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
    }

    private void addFormPair(JPanel panel, GridBagConstraints gbc, int idx, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = idx * 2;
        panel.add(UITheme.createFormLabel(label), gbc);
        gbc.gridy = idx * 2 + 1;
        panel.add(comp, gbc);
    }

    private void seleccionarEnvio() {
        int viewRow = enviosTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = enviosTable.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            mostrarSeleccion(currentList.get(modelRow));
        }
    }

    private void mostrarSeleccion(Envio e) {
        this.envioSeleccionado = e;
        lblGuiaSel.setText(e.getNumeroGuia());
        lblEstadoActual.setText(e.getEstadoActual().getEtiqueta());

        EstadoEnvio siguiente = e.getEstadoActual().siguiente();
        if (siguiente != null) {
            lblSiguientePermitido.setForeground(UITheme.SUCCESS_GREEN);
            lblSiguientePermitido.setText(siguiente.getEtiqueta());
            cmbNuevoEstado.setSelectedItem(siguiente);
        } else {
            lblSiguientePermitido.setForeground(UITheme.TEXT_MUTED);
            lblSiguientePermitido.setText("FINALIZADO (sin cambios permitidos)");
            cmbNuevoEstado.setSelectedItem(EstadoEnvio.ENTREGADO);
        }

        movModel.setRowCount(0);
        for (MovimientoEnvio m : e.getHistorial()) {
            movModel.addRow(new Object[] {
                    DateTimeUtil.formatDisplay(m.getFechaHora()),
                    m.getEstado().getEtiqueta(),
                    m.getUsuarioResponsable()
            });
        }
    }

    private void ejecutarActualizacion() {
        if (envioSeleccionado == null) {
            UITheme.showWarning(this, "Envío requerido", "Seleccione un envío de la bandeja para actualizar.");
            return;
        }
        EstadoEnvio nuevo = (EstadoEnvio) cmbNuevoEstado.getSelectedItem();
        try {
            Envio actualizado = controller.actualizarEstado(
                    envioSeleccionado.getNumeroGuia(),
                    nuevo,
                    txtObservacion.getText());
            txtObservacion.setText("");
            UITheme.showSuccess(this, "Estado actualizado",
                    "La guía " + actualizado.getNumeroGuia() + " pasó al estado "
                            + actualizado.getEstadoActual().getEtiqueta() + ".");
            String guiaActual = actualizado.getNumeroGuia();
            cargarListaFiltrada();
            reseleccionarGuia(guiaActual);
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Transición rechazada", ex.getMessage());
        }
    }

    private void reseleccionarGuia(String guia) {
        for (int i = 0; i < currentList.size(); i++) {
            if (currentList.get(i).getNumeroGuia().equalsIgnoreCase(guia)) {
                int viewIdx = enviosTable.convertRowIndexToView(i);
                if (viewIdx >= 0) {
                    enviosTable.setRowSelectionInterval(viewIdx, viewIdx);
                }
                mostrarSeleccion(currentList.get(i));
                return;
            }
        }
        limpiarSeleccion();
    }

    private void limpiarSeleccion() {
        envioSeleccionado = null;
        lblGuiaSel.setText("Seleccione un envío de la tabla");
        lblEstadoActual.setText("-");
        lblSiguientePermitido.setText("-");
        txtObservacion.setText("");
        movModel.setRowCount(0);
    }

    private void cargarListaFiltrada() {
        try {
            int idx = cmbFiltro.getSelectedIndex();
            switch (idx) {
                case 0:
                    currentList = controller.listarPendientes();
                    break;
                case 1:
                    currentList = controller.listarPorEstado(EstadoEnvio.RECIBIDO);
                    break;
                case 2:
                    currentList = controller.listarPorEstado(EstadoEnvio.EN_TRANSITO);
                    break;
                case 3:
                    currentList = controller.listarPorEstado(EstadoEnvio.EN_DESTINO);
                    break;
                case 4:
                default:
                    currentList = controller.listarTodos();
                    break;
            }

            enviosModel.setRowCount(0);
            for (Envio e : currentList) {
                enviosModel.addRow(new Object[] {
                        e.getNumeroGuia(),
                        DateTimeUtil.formatDisplay(e.getFechaRegistro()),
                        controller.resolverCiudadSucursal(e.getCodigoSucursalOrigen()),
                        controller.resolverCiudadSucursal(e.getCodigoSucursalDestino()),
                        controller.resolverNombreCliente(e.getCedulaDestinatario()),
                        e.getEstadoActual().getEtiqueta()
                });
            }
            if (currentList.isEmpty()) {
                limpiarSeleccion();
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar envíos", ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        cargarListaFiltrada();
    }
}
