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
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import ec.edu.ups.expresscargo.controller.UsuarioController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class UsuariosPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final UsuarioController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtUsername = UITheme.createTextField(16);
    private final JPasswordField txtPassword = UITheme.createPasswordField(16);
    private final JComboBox<Rol> cmbRol = UITheme.createComboBox();
    private final JTextField txtIdentificacion = UITheme.createTextField(16);
    private final JTextField txtNombres = UITheme.createTextField(16);
    private final JTextField txtApellidos = UITheme.createTextField(16);
    private final JTextField txtTelefono = UITheme.createTextField(16);
    private final JTextField txtCorreo = UITheme.createTextField(16);
    private final JCheckBox chkActivo = new JCheckBox("Usuario Activo", true);

    private List<Usuario> currentList = new ArrayList<>();
    private boolean editingMode = false;

    public UsuariosPanel(UsuarioController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        add(UITheme.createPageHeader(
                "Gestión de Usuarios y Roles",
                "Administre credenciales de acceso y permisos para Administrador, Ventanilla y Despacho"),
                BorderLayout.NORTH);

        for (Rol r : Rol.values()) {
            cmbRol.addItem(r);
        }

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        formCard.setPreferredSize(new Dimension(350, 500));

        JLabel lblFormTitle = new JLabel("Datos del Usuario");
        lblFormTitle.setFont(UITheme.FONT_SECTION);
        lblFormTitle.setForeground(UITheme.NAVY_DARK);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addFormField(fields, gbc, row++, "Usuario (login):", txtUsername);
        addFormField(fields, gbc, row++, "Contraseña:", txtPassword);
        addFormField(fields, gbc, row++, "Rol:", cmbRol);
        addFormField(fields, gbc, row++, "Identificación:", txtIdentificacion);
        addFormField(fields, gbc, row++, "Nombres:", txtNombres);
        addFormField(fields, gbc, row++, "Apellidos:", txtApellidos);
        addFormField(fields, gbc, row++, "Teléfono:", txtTelefono);
        addFormField(fields, gbc, row++, "Correo electrónico:", txtCorreo);

        gbc.gridx = 0;
        gbc.gridy = row * 2;
        chkActivo.setOpaque(false);
        fields.add(chkActivo, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setOpaque(false);
        StyledButton btnGuardar = new StyledButton("Guardar", StyledButton.Variant.PRIMARY);
        StyledButton btnNuevo = new StyledButton("Limpiar", StyledButton.Variant.OUTLINE);
        StyledButton btnEliminar = new StyledButton("Eliminar", StyledButton.Variant.DANGER);

        btnGuardar.addActionListener(e -> guardarUsuario());
        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnEliminar.addActionListener(e -> eliminarUsuario());

        btnRow.add(btnGuardar);
        btnRow.add(btnNuevo);
        btnRow.add(btnEliminar);

        formCard.add(lblFormTitle, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel lblList = new JLabel("Usuarios Registrados");
        lblList.setFont(UITheme.FONT_SECTION);
        lblList.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Usuario", "Nombre Completo", "Rol", "Identificación", "Teléfono", "Correo", "Estado" };
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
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

        tableCard.add(lblList, BorderLayout.NORTH);
        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.WEST);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int idx, String label, java.awt.Component comp) {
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
            Usuario u = currentList.get(modelRow);
            editingMode = true;
            txtUsername.setText(u.getUsername());
            txtUsername.setEnabled(false);
            txtPassword.setText(u.getPassword());
            cmbRol.setSelectedItem(u.getRol());
            txtIdentificacion.setText(u.getIdentificacion());
            txtNombres.setText(u.getNombres());
            txtApellidos.setText(u.getApellidos());
            txtTelefono.setText(u.getTelefono());
            txtCorreo.setText(u.getCorreo());
            chkActivo.setSelected(u.isActivo());
        }
    }

    private void guardarUsuario() {
        try {
            String user = txtUsername.getText();
            String pass = new String(txtPassword.getPassword());
            Rol rol = (Rol) cmbRol.getSelectedItem();

            if (editingMode) {
                controller.actualizarUsuario(user, pass, rol, txtIdentificacion.getText(),
                        txtNombres.getText(), txtApellidos.getText(), txtTelefono.getText(),
                        txtCorreo.getText(), chkActivo.isSelected());
                UITheme.showSuccess(this, "Usuario actualizado", "Los datos del usuario se actualizaron correctamente.");
            } else {
                controller.registrarUsuario(user, pass, rol, txtIdentificacion.getText(),
                        txtNombres.getText(), txtApellidos.getText(), txtTelefono.getText(),
                        txtCorreo.getText(), chkActivo.isSelected());
                UITheme.showSuccess(this, "Usuario registrado", "El usuario se registró y guardó en archivo.");
            }
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al guardar usuario", ex.getMessage());
        }
    }

    private void eliminarUsuario() {
        if (!editingMode || txtUsername.getText().trim().isEmpty()) {
            UITheme.showWarning(this, "Selección requerida", "Seleccione un usuario de la tabla para eliminar.");
            return;
        }
        String username = txtUsername.getText().trim();
        if (!UITheme.confirm(this, "Confirmar eliminación", "¿Desea eliminar permanentemente al usuario '" + username + "'?")) {
            return;
        }
        try {
            controller.eliminarUsuario(username);
            UITheme.showSuccess(this, "Usuario eliminado", "El usuario fue eliminado correctamente.");
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "No se pudo eliminar", ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        editingMode = false;
        txtUsername.setText("");
        txtUsername.setEnabled(true);
        txtPassword.setText("");
        cmbRol.setSelectedIndex(0);
        txtIdentificacion.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        chkActivo.setSelected(true);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        try {
            currentList = controller.listarUsuarios();
            tableModel.setRowCount(0);
            for (Usuario u : currentList) {
                tableModel.addRow(new Object[] {
                        u.getUsername(),
                        u.getNombreCompleto(),
                        u.getRol().getNombreMostrar(),
                        u.getIdentificacion(),
                        u.getTelefono(),
                        u.getCorreo(),
                        u.isActivo() ? "ACTIVO" : "INACTIVO"
                });
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar usuarios", ex.getMessage());
        }
    }
}
