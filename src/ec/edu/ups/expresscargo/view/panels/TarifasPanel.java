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

import ec.edu.ups.expresscargo.controller.TarifaController;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.CalculoTarifa;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.RoundedPanel;
import ec.edu.ups.expresscargo.view.components.StatusBadgeRenderer;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class TarifasPanel extends JPanel implements RefreshablePanel {

    private static final long serialVersionUID = 1L;

    private final TarifaController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtCodigo = UITheme.createTextField(16);
    private final JComboBox<Ruta> cmbRuta = UITheme.createComboBox();
    private final JTextField txtTarifaBase = UITheme.createTextField(16);
    private final JTextField txtPrecioKg = UITheme.createTextField(16);
    private final JTextField txtDescripcion = UITheme.createTextField(16);
    private final JCheckBox chkActiva = new JCheckBox("Tarifa Activa", true);

    private final JComboBox<Ruta> cmbRutaSim = UITheme.createComboBox();
    private final JTextField txtPesoSim = UITheme.createTextField(8);
    private final JLabel lblResultadoSim = new JLabel("Seleccione una ruta e ingrese un peso para simular el cálculo.");

    private List<Tarifa> currentList = new ArrayList<>();
    private boolean editingMode = false;

    public TarifasPanel(TarifaController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(UITheme.createPageHeader(
                "Gestión de Tarifas",
                "Configure la tarifa base y el costo por kilogramo para cada ruta activa"),
                BorderLayout.NORTH);
        top.add(UITheme.createInfoBanner(
                "<b>Nota de demostración:</b> Los valores precargados son tarifas referenciales de prueba editables desde esta pantalla y no corresponden a tarifas comerciales oficiales. Fórmula centralizada: <b>Total = Tarifa Base + (Peso kg × Precio/kg)</b>.",
                true),
                BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 12));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        formCard.setPreferredSize(new Dimension(360, 460));

        JLabel lblForm = new JLabel("Configuración de Tarifa");
        lblForm.setFont(UITheme.FONT_SECTION);
        lblForm.setForeground(UITheme.NAVY_DARK);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int r = 0;
        addField(fields, gbc, r++, "Código de tarifa (ej. TAR-007):", txtCodigo);
        addField(fields, gbc, r++, "Ruta asociada:", cmbRuta);
        addField(fields, gbc, r++, "Tarifa base (USD):", txtTarifaBase);
        addField(fields, gbc, r++, "Precio por kilogramo (USD/kg):", txtPrecioKg);
        addField(fields, gbc, r++, "Descripción:", txtDescripcion);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        chkActiva.setOpaque(false);
        fields.add(chkActiva, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setOpaque(false);
        StyledButton btnGuardar = new StyledButton("Guardar", StyledButton.Variant.PRIMARY);
        StyledButton btnLimpiar = new StyledButton("Limpiar", StyledButton.Variant.OUTLINE);
        StyledButton btnEliminar = new StyledButton("Eliminar", StyledButton.Variant.DANGER);

        btnGuardar.addActionListener(e -> guardarTarifa());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnEliminar.addActionListener(e -> eliminarTarifa());

        btnRow.add(btnGuardar);
        btnRow.add(btnLimpiar);
        btnRow.add(btnEliminar);

        formCard.add(lblForm, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        JPanel rightCol = new JPanel(new BorderLayout(0, 12));
        rightCol.setOpaque(false);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel lblList = new JLabel("Tarifas Registradas");
        lblList.setFont(UITheme.FONT_SECTION);
        lblList.setForeground(UITheme.NAVY_DARK);

        String[] cols = { "Código", "Ruta", "Tarifa Base", "Precio / kg", "Descripción", "Estado" };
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

        RoundedPanel simCard = new RoundedPanel(new BorderLayout(0, 8));
        simCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel lblSimTitle = new JLabel("Simulador de Cálculo de Tarifa");
        lblSimTitle.setFont(UITheme.FONT_SECTION);
        lblSimTitle.setForeground(UITheme.NAVY_DARK);

        JPanel simControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        simControls.setOpaque(false);
        cmbRutaSim.setPreferredSize(new Dimension(240, 34));
        txtPesoSim.setText("2.5");
        StyledButton btnSimular = new StyledButton("Calcular", StyledButton.Variant.ACCENT);
        btnSimular.addActionListener(e -> simularCalculo());

        simControls.add(new JLabel("Ruta:"));
        simControls.add(cmbRutaSim);
        simControls.add(new JLabel("Peso (kg):"));
        simControls.add(txtPesoSim);
        simControls.add(btnSimular);

        lblResultadoSim.setFont(UITheme.FONT_BOLD);
        lblResultadoSim.setForeground(UITheme.PRIMARY_BLUE);

        simCard.add(lblSimTitle, BorderLayout.NORTH);
        simCard.add(simControls, BorderLayout.CENTER);
        simCard.add(lblResultadoSim, BorderLayout.SOUTH);

        rightCol.add(tableCard, BorderLayout.CENTER);
        rightCol.add(simCard, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.WEST);
        body.add(rightCol, BorderLayout.CENTER);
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
            Tarifa t = currentList.get(modelRow);
            editingMode = true;
            txtCodigo.setText(t.getCodigo());
            txtCodigo.setEnabled(false);
            seleccionarRuta(cmbRuta, t.getCodigoRuta());
            txtTarifaBase.setText(t.getTarifaBase().toPlainString());
            txtPrecioKg.setText(t.getPrecioPorKg().toPlainString());
            txtDescripcion.setText(t.getDescripcion());
            chkActiva.setSelected(t.isActivo());
        }
    }

    private void seleccionarRuta(JComboBox<Ruta> combo, String codigoRuta) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Ruta r = combo.getItemAt(i);
            if (r != null && r.getCodigo().equalsIgnoreCase(codigoRuta)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void guardarTarifa() {
        Ruta ruta = (Ruta) cmbRuta.getSelectedItem();
        if (ruta == null) {
            UITheme.showError(this, "Ruta requerida", "Debe seleccionar una ruta activa.");
            return;
        }
        try {
            if (editingMode) {
                controller.actualizarTarifa(txtCodigo.getText(), ruta.getCodigo(),
                        txtTarifaBase.getText(), txtPrecioKg.getText(),
                        txtDescripcion.getText(), chkActiva.isSelected());
                UITheme.showSuccess(this, "Tarifa actualizada", "La tarifa se actualizó correctamente.");
            } else {
                controller.registrarTarifa(txtCodigo.getText(), ruta.getCodigo(),
                        txtTarifaBase.getText(), txtPrecioKg.getText(),
                        txtDescripcion.getText(), chkActiva.isSelected());
                UITheme.showSuccess(this, "Tarifa registrada", "La tarifa se guardó correctamente.");
            }
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Validación de tarifa", ex.getMessage());
        }
    }

    private void eliminarTarifa() {
        if (!editingMode || txtCodigo.getText().trim().isEmpty()) {
            UITheme.showWarning(this, "Selección requerida", "Seleccione una tarifa de la tabla para eliminar.");
            return;
        }
        String code = txtCodigo.getText().trim();
        if (!UITheme.confirm(this, "Confirmar eliminación", "¿Desea eliminar la tarifa " + code + "?")) {
            return;
        }
        try {
            controller.eliminarTarifa(code);
            UITheme.showSuccess(this, "Tarifa eliminada", "Tarifa eliminada correctamente.");
            limpiarFormulario();
            refreshData();
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "No se pudo eliminar", ex.getMessage());
        }
    }

    private void simularCalculo() {
        Ruta ruta = (Ruta) cmbRutaSim.getSelectedItem();
        if (ruta == null) {
            UITheme.showWarning(this, "Ruta requerida", "Seleccione una ruta para simular.");
            return;
        }
        try {
            CalculoTarifa c = controller.simularCalculo(ruta.getCodigo(), txtPesoSim.getText());
            lblResultadoSim.setForeground(UITheme.SUCCESS_GREEN);
            lblResultadoSim.setText(String.format(
                    "Desglose: Base $%s + (%.2f kg × $%s/kg = $%s)  ⇒  TOTAL: $%s",
                    c.getTarifaBase().toPlainString(),
                    c.getPesoKg(),
                    c.getPrecioPorKg().toPlainString(),
                    c.getCostoPorPeso().toPlainString(),
                    c.getCostoTotal().toPlainString()));
        } catch (ExpressCargoException ex) {
            lblResultadoSim.setForeground(UITheme.DANGER_RED);
            lblResultadoSim.setText(ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        editingMode = false;
        txtCodigo.setText("");
        txtCodigo.setEnabled(true);
        if (cmbRuta.getItemCount() > 0) {
            cmbRuta.setSelectedIndex(0);
        }
        txtTarifaBase.setText("");
        txtPrecioKg.setText("");
        txtDescripcion.setText("");
        chkActiva.setSelected(true);
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        try {
            List<Ruta> rutas = controller.listarRutasActivas();
            cmbRuta.removeAllItems();
            cmbRutaSim.removeAllItems();
            for (Ruta r : rutas) {
                cmbRuta.addItem(r);
                cmbRutaSim.addItem(r);
            }

            currentList = controller.listarTarifas();
            tableModel.setRowCount(0);
            for (Tarifa t : currentList) {
                tableModel.addRow(new Object[] {
                        t.getCodigo(),
                        controller.resolverResumenRuta(t.getCodigoRuta()),
                        "$" + t.getTarifaBase().toPlainString(),
                        "$" + t.getPrecioPorKg().toPlainString(),
                        t.getDescripcion(),
                        t.isActivo() ? "ACTIVA" : "INACTIVA"
                });
            }
        } catch (ExpressCargoException ex) {
            UITheme.showError(this, "Error al cargar tarifas", ex.getMessage());
        }
    }
}
