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
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.RutaController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class RutasPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final RutaController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtCodigo = UITheme.createTextField(16);
    private final JComboBox<Sucursal> cmbOrigen = UITheme.createComboBox();
    private final JComboBox<Sucursal> cmbDestino = UITheme.createComboBox();
    private final JTextField txtDistancia = UITheme.createTextField(16);
    private final JTextField txtTiempo = UITheme.createTextField(16);
    private final JCheckBox chkActiva = new JCheckBox("Ruta Activa", true);

    private List<Ruta> currentList = new ArrayList<>();
    private boolean editingMode = false;

    public RutasPanel(RutaController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        add(UITheme.createPageHeader(
                "Gestión de Rutas",
                "Configure los trayectos autorizados entre sucursales para habilitar tarifas y envíos"),
                BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        formCard.setPreferredSize(new Dimension(360, 480));

        JLabel lblForm = new JLabel("Configuración de Ruta");
        lblForm.setFont(UITheme.FONT_SECTION);
        lblForm.setForeground(UITheme.NAVY_DARK);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 2, 5, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int r = 0;
        addField(fields, gbc, r++, "Código de ruta (ej. RUT-UIO-GYE):", txtCodigo);
        addField(fields, gbc, r++, "Sucursal de origen:", cmbOrigen);
        addField(fields, gbc, r++, "Sucursal de destino:", cmbDestino);
        addField(fields, gbc, r++, "Distancia estimada (km):", txtDistancia);
        addField(fields, gbc, r++, "Tiempo estimado (horas):", txtTiempo);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        chkActiva.setOpaque(false);
        fields.add(chkActiva, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setOpaque(false);
        StyledButton btnGuardar = new StyledButton("Guardar", StyledButton.Variant.PRIMARY);
        StyledButton btnLimpiar = new StyledButton("Limpiar", StyledButton.Variant.OUTLINE);
        StyledButton btnEliminar = new StyledButton("Eliminar", StyledButton.Variant.DANGER);

        btnGuardar.addActionListener(e -> guardarRuta());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnEliminar.addActionListener(e -> eliminarRuta());

        btnRow.add(btnGuardar);
        btnRow.add(btnLimpiar);
        btnRow.add(btnEliminar);

        formCard.add(lblForm, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel lblList = new JLabel("Rutas Configuradas");
        lblList.setFont(UITheme.FONT_SECTION);
        lblList.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Código", "Sucursal Origen", "Sucursal Destino", "Distancia (km)", "Tiempo (h)", "Estado" };
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionada();
            }
        });

        tableCard.add(lblList, BorderLayout.NORTH);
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

    private void cargarSeleccionada() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            Ruta ruta = currentList.get(modelRow);
            editingMode = true;
            txtCodigo.setText(ruta.getCodigo());
            txtCodigo.setEnabled(false);
            seleccionarSucursal(cmbOrigen, ruta.getCodigoSucursalOrigen());
            seleccionarSucursal(cmbDestino, ruta.getCodigoSucursalDestino());
            txtDistancia.setText(String.valueOf(ruta.getDistanciaKm()));
            txtTiempo.setText(String.valueOf(ruta.getTiempoEstimadoHoras()));
            chkActiva.setSelected(ruta.isActivo());
        }
    }

    private void seleccionarSucursal(JComboBox<Sucursal> combo, String codigo) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Sucursal s = combo.getItemAt(i);
            if (s != null && s.getCodigo().equalsIgnoreCase(codigo)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void guardarRuta() {
        Sucursal origen = (Sucursal) cmbOrigen.getSelectedItem();
        Sucursal destino = (Sucursal) cmbDestino.getSelectedItem();
        if (origen == null || destino == null) {
            UITheme.showError(this, "Datos incompletos", "Debe seleccionar sucursal de origen y destino.");
            return;
        }
        try {
            if (editingMode) {
                controller.actualizarRuta(txtCodigo.getText(), origen.getCodigo(), destino.getCodigo(),
                        txtDistancia.getText(), txtTiempo.getText(), chkActiva.isSelected());
                UITheme.showSuccess(this, "Ruta actualizada", "La ruta fue actualizada correctamente.");
            } else {
                controller.registrarRuta(txtCodigo.getText(), origen.getCodigo(), destino.getCodigo(),
                        txtDistancia.getText(), txtTiempo.getText(), chkActiva.isSelected());
                UITheme.showSuccess(this, "Ruta registrada", "Nueva ruta guardada correctamente.");
            }
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Validación de ruta", ex.getMessage());
        }
    }

    private void eliminarRuta() {
        if (!editingMode || txtCodigo.getText().trim().isEmpty()) {
            UITheme.showWarning(this, "Selección requerida", "Seleccione una ruta de la tabla para eliminar.");
            return;
        }
        String code = txtCodigo.getText().trim();
        if (!UITheme.confirm(this, "Confirmar eliminación", "¿Desea eliminar la ruta " + code + "?")) {
            return;
        }
        try {
            controller.eliminarRuta(code);
            UITheme.showSuccess(this, "Ruta eliminada", "Ruta eliminada correctamente.");
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "No se pudo eliminar", ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        editingMode = false;
        txtCodigo.setText("");
        txtCodigo.setEnabled(true);
        if (cmbOrigen.getItemCount() > 0) {
            cmbOrigen.setSelectedIndex(0);
        }
        if (cmbDestino.getItemCount() > 1) {
            cmbDestino.setSelectedIndex(1);
        }
        txtDistancia.setText("");
        txtTiempo.setText("");
        chkActiva.setSelected(true);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        try {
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

            currentList = controller.listarRutas();
            tableModel.setRowCount(0);
            for (Ruta r : currentList) {
                tableModel.addRow(new Object[] {
                        r.getCodigo(),
                        controller.resolverSucursal(r.getCodigoSucursalOrigen()),
                        controller.resolverSucursal(r.getCodigoSucursalDestino()),
                        String.format("%.1f", r.getDistanciaKm()),
                        r.getTiempoEstimadoHoras() + " h",
                        r.isActivo() ? "ACTIVA" : "INACTIVA"
                });
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar rutas", ex.getMessage());
        }
    }
}
