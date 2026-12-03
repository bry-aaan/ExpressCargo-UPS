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

import ec.edu.ups.expresscargo.controller.ClienteController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class ClientesPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final ClienteController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtIdentificacion = UITheme.createTextField(16);
    private final JTextField txtNombres = UITheme.createTextField(16);
    private final JTextField txtApellidos = UITheme.createTextField(16);
    private final JTextField txtTelefono = UITheme.createTextField(16);
    private final JTextField txtDireccion = UITheme.createTextField(16);
    private final JTextField txtCiudad = UITheme.createTextField(16);
    private final JTextField txtCorreo = UITheme.createTextField(16);
    private final JCheckBox chkActivo = new JCheckBox("Cliente Activo", true);
    private final JTextField txtBuscar = UITheme.createTextField(18);

    private List<Cliente> currentList = new ArrayList<>();
    private boolean editingMode = false;

    public ClientesPanel(ClienteController controller, boolean canDelete) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        add(UITheme.createPageHeader(
                "Gestión de Clientes",
                "Registre y administre los datos de remitentes y destinatarios de encomiendas"),
                BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        formCard.setPreferredSize(new Dimension(350, 520));

        JLabel lblFormTitle = new JLabel("Ficha del Cliente");
        lblFormTitle.setFont(UITheme.FONT_SECTION);
        lblFormTitle.setForeground(UITheme.NAVY_DARK);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int r = 0;
        addField(fields, gbc, r++, "Identificación (Cédula 10 o RUC 13):", txtIdentificacion);
        addField(fields, gbc, r++, "Nombres:", txtNombres);
        addField(fields, gbc, r++, "Apellidos:", txtApellidos);
        addField(fields, gbc, r++, "Teléfono:", txtTelefono);
        addField(fields, gbc, r++, "Dirección:", txtDireccion);
        addField(fields, gbc, r++, "Ciudad:", txtCiudad);
        addField(fields, gbc, r++, "Correo electrónico:", txtCorreo);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        chkActivo.setOpaque(false);
        fields.add(chkActivo, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setOpaque(false);
        StyledButton btnGuardar = new StyledButton("Guardar", StyledButton.Variant.PRIMARY);
        StyledButton btnLimpiar = new StyledButton("Limpiar", StyledButton.Variant.OUTLINE);
        btnGuardar.addActionListener(e -> guardarCliente());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRow.add(btnGuardar);
        btnRow.add(btnLimpiar);

        if (canDelete) {
            StyledButton btnEliminar = new StyledButton("Eliminar", StyledButton.Variant.DANGER);
            btnEliminar.addActionListener(e -> eliminarCliente());
            btnRow.add(btnEliminar);
        }

        formCard.add(lblFormTitle, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        JLabel lblList = new JLabel("Clientes Registrados");
        lblList.setFont(UITheme.FONT_SECTION);
        lblList.setForeground(UITheme.NAVY_DARK);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchControls.setOpaque(false);
        StyledButton btnBuscar = new StyledButton("Buscar", StyledButton.Variant.SECONDARY);
        btnBuscar.setPreferredSize(new Dimension(92, 34));
        btnBuscar.addActionListener(e -> buscarClientes());
        txtBuscar.addActionListener(e -> buscarClientes());
        searchControls.add(new JLabel("Filtro:"));
        searchControls.add(txtBuscar);
        searchControls.add(btnBuscar);

        searchBar.add(lblList, BorderLayout.WEST);
        searchBar.add(searchControls, BorderLayout.EAST);

        String[] cols = { "Identificación", "Nombres y Apellidos", "Teléfono", "Ciudad", "Dirección", "Correo", "Estado" };
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionado();
            }
        });

        tableCard.add(searchBar, BorderLayout.NORTH);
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

    private void cargarSeleccionado() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            Cliente c = currentList.get(modelRow);
            editingMode = true;
            txtIdentificacion.setText(c.getIdentificacion());
            txtIdentificacion.setEnabled(false);
            txtNombres.setText(c.getNombres());
            txtApellidos.setText(c.getApellidos());
            txtTelefono.setText(c.getTelefono());
            txtDireccion.setText(c.getDireccion());
            txtCiudad.setText(c.getCiudad());
            txtCorreo.setText(c.getCorreo());
            chkActivo.setSelected(c.isActivo());
        }
    }

    private void guardarCliente() {
        try {
            if (editingMode) {
                controller.actualizarCliente(txtIdentificacion.getText(), txtNombres.getText(),
                        txtApellidos.getText(), txtTelefono.getText(), txtDireccion.getText(),
                        txtCiudad.getText(), txtCorreo.getText(), chkActivo.isSelected());
                UITheme.showSuccess(this, "Cliente actualizado", "Los datos del cliente fueron actualizados.");
            } else {
                controller.registrarCliente(txtIdentificacion.getText(), txtNombres.getText(),
                        txtApellidos.getText(), txtTelefono.getText(), txtDireccion.getText(),
                        txtCiudad.getText(), txtCorreo.getText(), chkActivo.isSelected());
                UITheme.showSuccess(this, "Cliente registrado", "El cliente fue guardado exitosamente.");
            }
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Validación de cliente", ex.getMessage());
        }
    }

    private void eliminarCliente() {
        if (!editingMode || txtIdentificacion.getText().trim().isEmpty()) {
            UITheme.showWarning(this, "Selección requerida", "Seleccione un cliente de la tabla para eliminar.");
            return;
        }
        String id = txtIdentificacion.getText().trim();
        if (!UITheme.confirm(this, "Confirmar eliminación", "¿Desea eliminar al cliente con identificación " + id + "?")) {
            return;
        }
        try {
            controller.eliminarCliente(id);
            UITheme.showSuccess(this, "Cliente eliminado", "Registro eliminado correctamente.");
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "No se pudo eliminar", ex.getMessage());
        }
    }

    private void buscarClientes() {
        try {
            currentList = controller.buscarClientes(txtBuscar.getText());
            poblarTabla(currentList);
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error de búsqueda", ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        editingMode = false;
        txtIdentificacion.setText("");
        txtIdentificacion.setEnabled(true);
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
        txtCiudad.setText("");
        txtCorreo.setText("");
        chkActivo.setSelected(true);
        table.clearSelection();
    }

    private void poblarTabla(List<Cliente> clientes) {
        tableModel.setRowCount(0);
        for (Cliente c : clientes) {
            tableModel.addRow(new Object[] {
                    c.getIdentificacion(),
                    c.getNombreCompleto(),
                    c.getTelefono(),
                    c.getCiudad(),
                    c.getDireccion(),
                    c.getCorreo(),
                    c.isActivo() ? "ACTIVO" : "INACTIVO"
            });
        }
    }

    @Override
    public void refreshData() {
        try {
            txtBuscar.setText("");
            currentList = controller.listarClientes();
            poblarTabla(currentList);
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar clientes", ex.getMessage());
        }
    }
}
