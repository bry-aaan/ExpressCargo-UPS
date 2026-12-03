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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.SucursalController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class SucursalesPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final SucursalController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtCodigo = UITheme.createTextField(16);
    private final JTextField txtNombre = UITheme.createTextField(16);
    private final JTextField txtCiudad = UITheme.createTextField(16);
    private final JTextField txtDireccion = UITheme.createTextField(16);
    private final JTextField txtTelefono = UITheme.createTextField(16);
    private final JCheckBox chkActiva = new JCheckBox("Sucursal Activa", true);

    private List<Sucursal> currentList = new ArrayList<>();
    private boolean editingMode = false;

    public SucursalesPanel(SucursalController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        add(UITheme.createPageHeader(
                "Gestión de Sucursales",
                "Registre, modifique o elimine las agencias de origen y destino a nivel nacional"),
                BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        formCard.setPreferredSize(new Dimension(350, 480));

        JLabel lblForm = new JLabel("Datos de la Sucursal");
        lblForm.setFont(UITheme.FONT_SECTION);
        lblForm.setForeground(UITheme.NAVY_DARK);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 2, 5, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int r = 0;
        addField(fields, gbc, r++, "Código único (ej. SUC-MNT):", txtCodigo);
        addField(fields, gbc, r++, "Nombre de la sucursal:", txtNombre);
        addField(fields, gbc, r++, "Ciudad:", txtCiudad);
        addField(fields, gbc, r++, "Dirección:", txtDireccion);
        addField(fields, gbc, r++, "Teléfono:", txtTelefono);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        chkActiva.setOpaque(false);
        fields.add(chkActiva, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setOpaque(false);
        StyledButton btnGuardar = new StyledButton("Guardar", StyledButton.Variant.PRIMARY);
        StyledButton btnLimpiar = new StyledButton("Limpiar", StyledButton.Variant.OUTLINE);
        StyledButton btnEliminar = new StyledButton("Eliminar", StyledButton.Variant.DANGER);

        btnGuardar.addActionListener(e -> guardarSucursal());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnEliminar.addActionListener(e -> eliminarSucursal());

        btnRow.add(btnGuardar);
        btnRow.add(btnLimpiar);
        btnRow.add(btnEliminar);

        formCard.add(lblForm, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel lblList = new JLabel("Red de Sucursales");
        lblList.setFont(UITheme.FONT_SECTION);
        lblList.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Código", "Nombre", "Ciudad", "Dirección", "Teléfono", "Estado" };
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
            Sucursal s = currentList.get(modelRow);
            editingMode = true;
            txtCodigo.setText(s.getCodigo());
            txtCodigo.setEnabled(false);
            txtNombre.setText(s.getNombre());
            txtCiudad.setText(s.getCiudad());
            txtDireccion.setText(s.getDireccion());
            txtTelefono.setText(s.getTelefono());
            chkActiva.setSelected(s.isActivo());
        }
    }

    private void guardarSucursal() {
        try {
            if (editingMode) {
                controller.actualizarSucursal(txtCodigo.getText(), txtNombre.getText(),
                        txtCiudad.getText(), txtDireccion.getText(), txtTelefono.getText(), chkActiva.isSelected());
                UITheme.showSuccess(this, "Sucursal actualizada", "Los datos de la sucursal se actualizaron.");
            } else {
                controller.registrarSucursal(txtCodigo.getText(), txtNombre.getText(),
                        txtCiudad.getText(), txtDireccion.getText(), txtTelefono.getText(), chkActiva.isSelected());
                UITheme.showSuccess(this, "Sucursal registrada", "Nueva sucursal guardada correctamente.");
            }
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Validación de sucursal", ex.getMessage());
        }
    }

    private void eliminarSucursal() {
        if (!editingMode || txtCodigo.getText().trim().isEmpty()) {
            UITheme.showWarning(this, "Selección requerida", "Seleccione una sucursal de la tabla para eliminar.");
            return;
        }
        String code = txtCodigo.getText().trim();
        if (!UITheme.confirm(this, "Confirmar eliminación", "¿Desea eliminar la sucursal " + code + "?")) {
            return;
        }
        try {
            controller.eliminarSucursal(code);
            UITheme.showSuccess(this, "Sucursal eliminada", "Sucursal eliminada correctamente.");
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
        txtNombre.setText("");
        txtCiudad.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        chkActiva.setSelected(true);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        try {
            currentList = controller.listarSucursales();
            tableModel.setRowCount(0);
            for (Sucursal s : currentList) {
                tableModel.addRow(new Object[] {
                        s.getCodigo(),
                        s.getNombre(),
                        s.getCiudad(),
                        s.getDireccion(),
                        s.getTelefono(),
                        s.isActivo() ? "ACTIVA" : "INACTIVA"
                });
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar sucursales", ex.getMessage());
        }
    }
}
