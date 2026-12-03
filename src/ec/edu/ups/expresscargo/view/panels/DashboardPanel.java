package ec.edu.ups.expresscargo.view.panels;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.MainController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.util.DateTimeUtil;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.MainFrame;
import ec.edu.ups.expresscargo.view.components.KpiCard;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class DashboardPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final MainController controller;
    private final Consumer<String> navigator;

    private final KpiCard cardTotal;
    private final KpiCard cardPendientes;
    private final KpiCard cardEnTransito;
    private final KpiCard cardEntregados;
    private final DefaultTableModel tableModel;

    public DashboardPanel(MainController controller, Consumer<String> navigator) {
        this.controller = controller;
        this.navigator = navigator;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        Usuario u = controller.getUsuarioActual();
        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(UITheme.createPageHeader(
                "Hola, " + u.getNombres(),
                "Resumen operativo del sistema — Rol: " + u.getRol().getNombreMostrar()
                        + " (" + u.getRol().getDescripcion() + ")"),
                BorderLayout.NORTH);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        cardTotal = new KpiCard("Envíos Registrados", "0", "Total histórico en archivo", UITheme.PRIMARY_BLUE);
        cardPendientes = new KpiCard("Envíos Pendientes", "0", "En proceso de entrega", UITheme.ACCENT_AMBER);
        cardEnTransito = new KpiCard("En Tránsito", "0", "Movilizados entre ciudades", UITheme.NAVY_MEDIUM);
        cardEntregados = new KpiCard("Envíos Entregados", "0", "Completados exitosamente", UITheme.SUCCESS_GREEN);

        kpiGrid.add(cardTotal);
        kpiGrid.add(cardPendientes);
        kpiGrid.add(cardEnTransito);
        kpiGrid.add(cardEntregados);
        topSection.add(kpiGrid, BorderLayout.CENTER);

        RoundedPanel quickCard = new RoundedPanel(new BorderLayout(12, 0));
        quickCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel lblQuick = new JLabel("Accesos rápidos autorizados");
        lblQuick.setFont(UITheme.FONT_SECTION);
        lblQuick.setForeground(UITheme.NAVY_DARK);

        JPanel quickButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quickButtons.setOpaque(false);

        if (controller.tieneRol(Rol.ADMINISTRADOR, Rol.VENTANILLA)) {
            StyledButton btnNuevoEnvio = new StyledButton("+ Nuevo Envío", StyledButton.Variant.ACCENT);
            btnNuevoEnvio.addActionListener(e -> this.navigator.accept(MainFrame.MOD_ENVIOS));
            quickButtons.add(btnNuevoEnvio);

            StyledButton btnClientes = new StyledButton("Clientes", StyledButton.Variant.PRIMARY);
            btnClientes.addActionListener(e -> this.navigator.accept(MainFrame.MOD_CLIENTES));
            quickButtons.add(btnClientes);
        }
        if (controller.tieneRol(Rol.ADMINISTRADOR, Rol.DESPACHO)) {
            StyledButton btnDespacho = new StyledButton("Actualizar Estados", StyledButton.Variant.SUCCESS);
            btnDespacho.addActionListener(e -> this.navigator.accept(MainFrame.MOD_DESPACHO));
            quickButtons.add(btnDespacho);
        }
        StyledButton btnTracking = new StyledButton("Consultar Guía", StyledButton.Variant.OUTLINE);
        btnTracking.addActionListener(e -> this.navigator.accept(MainFrame.MOD_SEGUIMIENTO));
        quickButtons.add(btnTracking);

        quickCard.add(lblQuick, BorderLayout.WEST);
        quickCard.add(quickButtons, BorderLayout.EAST);
        topSection.add(quickCard, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel lblTableTitle = new JLabel("Últimos Envíos Registrados");
        lblTableTitle.setFont(UITheme.FONT_SECTION);
        lblTableTitle.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Guía", "Fecha", "Remitente", "Destinatario", "Origen", "Destino", "Peso (kg)", "Total", "Estado" };
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(8).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(135);
        table.getColumnModel().getColumn(8).setPreferredWidth(120);

        tableCard.add(lblTableTitle, BorderLayout.NORTH);
        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            int total = controller.getTotalEnvios();
            int pendientes = controller.getEnviosPendientes();
            int transito = controller.getEnviosEnTransito();
            int entregados = controller.getEnviosEntregados();
            int clientes = controller.getTotalClientes();
            int sucursales = controller.getTotalSucursalesActivas();

            cardTotal.setValue(String.valueOf(total));
            cardTotal.setHelperText(clientes + " clientes • " + sucursales + " sucursales activas");
            cardPendientes.setValue(String.valueOf(pendientes));
            cardEnTransito.setValue(String.valueOf(transito));
            cardEntregados.setValue(String.valueOf(entregados));

            tableModel.setRowCount(0);
            List<Envio> envios = controller.getEnviosRecientes();
            for (Envio e : envios) {
                tableModel.addRow(new Object[] {
                        e.getNumeroGuia(),
                        DateTimeUtil.formatDisplay(e.getFechaRegistro()),
                        controller.resolverNombreCliente(e.getCedulaRemitente()),
                        controller.resolverNombreCliente(e.getCedulaDestinatario()),
                        controller.resolverNombreSucursal(e.getCodigoSucursalOrigen()),
                        controller.resolverNombreSucursal(e.getCodigoSucursalDestino()),
                        String.format("%.2f", e.getPesoKg()),
                        "$" + e.getCostoTotal().toPlainString(),
                        e.getEstadoActual().getEtiqueta()
                });
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar indicadores", ex.getMessage());
        }
    }
}
