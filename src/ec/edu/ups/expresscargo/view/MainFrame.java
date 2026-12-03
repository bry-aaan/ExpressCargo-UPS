package ec.edu.ups.expresscargo.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ec.edu.ups.expresscargo.controller.AppContext;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.util.DateTimeUtil;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.LogoIconPanel;
import ec.edu.ups.expresscargo.view.components.StyledButton;
import ec.edu.ups.expresscargo.view.panels.ClientesPanel;
import ec.edu.ups.expresscargo.view.panels.DashboardPanel;
import ec.edu.ups.expresscargo.view.panels.DespachoPanel;
import ec.edu.ups.expresscargo.view.panels.RefreshablePanel;
import ec.edu.ups.expresscargo.view.panels.RegistroEnvioPanel;
import ec.edu.ups.expresscargo.view.panels.RutasPanel;
import ec.edu.ups.expresscargo.view.panels.SeguimientoPanel;
import ec.edu.ups.expresscargo.view.panels.SucursalesPanel;
import ec.edu.ups.expresscargo.view.panels.TarifasPanel;
import ec.edu.ups.expresscargo.view.panels.UsuariosPanel;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String MOD_DASHBOARD = "DASHBOARD";
    public static final String MOD_ENVIOS = "ENVIOS";
    public static final String MOD_SEGUIMIENTO = "SEGUIMIENTO";
    public static final String MOD_DESPACHO = "DESPACHO";
    public static final String MOD_CLIENTES = "CLIENTES";
    public static final String MOD_SUCURSALES = "SUCURSALES";
    public static final String MOD_RUTAS = "RUTAS";
    public static final String MOD_TARIFAS = "TARIFAS";
    public static final String MOD_USUARIOS = "USUARIOS";

    private final AppContext context;
    private final Usuario usuarioActual;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JLabel lblActiveModule;
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, RefreshablePanel> modules = new LinkedHashMap<>();
    private final Map<String, String> moduleTitles = new LinkedHashMap<>();
    private String currentModuleKey;

    public MainFrame(AppContext context, Usuario usuarioActual) {
        this.context = context;
        this.usuarioActual = usuarioActual;
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.contentPanel.setBackground(UITheme.BG_APP);
        this.contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        this.lblActiveModule = new JLabel("Panel Principal");

        setTitle("ExpressCargo — " + usuarioActual.getNombreCompleto()
                + " (" + usuarioActual.getRol().getNombreMostrar() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        JPanel sidebar = buildSidebar();
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UITheme.BG_APP);
        mainArea.add(buildTopBar(), BorderLayout.NORTH);
        mainArea.add(contentPanel, BorderLayout.CENTER);

        registerAuthorizedModules();

        root.add(sidebar, BorderLayout.WEST);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);

        navigateTo(MOD_DASHBOARD);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(248, 780));

        JPanel brandHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        brandHeader.setBackground(UITheme.NAVY_DARK);
        brandHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.NAVY_MEDIUM));
        brandHeader.add(new LogoIconPanel(36));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel lblName = new JLabel("EXPRESSCARGO");
        lblName.setFont(UITheme.FONT_SECTION.deriveFont(16f));
        lblName.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Gestión de Encomiendas");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(new Color(148, 163, 184));
        brandText.add(lblName);
        brandText.add(lblSub);
        brandHeader.add(brandText);

        JPanel menuContainer = new JPanel();
        menuContainer.setBackground(UITheme.NAVY_DARK);
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));

        Rol rol = usuarioActual.getRol();
        addNavSection(menuContainer, "OPERACIÓN");
        addNavItem(menuContainer, MOD_DASHBOARD, "Panel Principal");

        if (rol == Rol.ADMINISTRADOR || rol == Rol.VENTANILLA) {
            addNavItem(menuContainer, MOD_ENVIOS, "Registro de Envíos y Guías");
        }
        addNavItem(menuContainer, MOD_SEGUIMIENTO, "Seguimiento de Paquetes");
        if (rol == Rol.ADMINISTRADOR || rol == Rol.DESPACHO) {
            addNavItem(menuContainer, MOD_DESPACHO, "Despacho y Estados");
        }

        if (rol == Rol.ADMINISTRADOR || rol == Rol.VENTANILLA) {
            menuContainer.add(Box.createVerticalStrut(12));
            addNavSection(menuContainer, "CATÁLOGOS");
            addNavItem(menuContainer, MOD_CLIENTES, "Gestión de Clientes");
        }

        if (rol == Rol.ADMINISTRADOR) {
            addNavItem(menuContainer, MOD_SUCURSALES, "Gestión de Sucursales");
            addNavItem(menuContainer, MOD_RUTAS, "Gestión de Rutas");
            addNavItem(menuContainer, MOD_TARIFAS, "Gestión de Tarifas");
            menuContainer.add(Box.createVerticalStrut(12));
            addNavSection(menuContainer, "SEGURIDAD");
            addNavItem(menuContainer, MOD_USUARIOS, "Gestión de Usuarios");
        }

        JPanel userFooter = new JPanel();
        userFooter.setBackground(UITheme.NAVY_MEDIUM);
        userFooter.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        userFooter.setLayout(new BoxLayout(userFooter, BoxLayout.Y_AXIS));

        JLabel lblUserName = new JLabel(usuarioActual.getNombreCompleto());
        lblUserName.setFont(UITheme.FONT_BOLD);
        lblUserName.setForeground(Color.WHITE);
        lblUserName.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblRoleBadge = new JLabel("Rol: " + usuarioActual.getRol().getNombreMostrar());
        lblRoleBadge.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        lblRoleBadge.setForeground(UITheme.ACCENT_GOLD);
        lblRoleBadge.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblUsername = new JLabel("@" + usuarioActual.getUsername());
        lblUsername.setFont(UITheme.FONT_SMALL);
        lblUsername.setForeground(new Color(148, 163, 184));
        lblUsername.setAlignmentX(LEFT_ALIGNMENT);

        StyledButton btnLogout = new StyledButton("Cerrar Sesión", StyledButton.Variant.DANGER);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> cerrarSesion());

        userFooter.add(lblUserName);
        userFooter.add(Box.createVerticalStrut(2));
        userFooter.add(lblRoleBadge);
        userFooter.add(Box.createVerticalStrut(2));
        userFooter.add(lblUsername);
        userFooter.add(Box.createVerticalStrut(10));
        userFooter.add(btnLogout);

        sidebar.add(brandHeader, BorderLayout.NORTH);
        sidebar.add(menuContainer, BorderLayout.CENTER);
        sidebar.add(userFooter, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavSection(JPanel parent, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD, 10f));
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 8));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
    }

    private void addNavItem(JPanel parent, String key, String label) {
        moduleTitles.put(key, label);
        JButton btn = new JButton("  " + label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(UITheme.FONT_REGULAR.deriveFont(13f));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(UITheme.NAVY_DARK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(224, 38));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 10));
        btn.setAlignmentX(LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!key.equals(currentModuleKey)) {
                    btn.setBackground(UITheme.NAVY_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!key.equals(currentModuleKey)) {
                    btn.setBackground(UITheme.NAVY_DARK);
                }
            }
        });
        btn.addActionListener(e -> navigateTo(key));

        navButtons.put(key, btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(4));
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SOFT),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        lblActiveModule.setFont(UITheme.FONT_SECTION.deriveFont(16f));
        lblActiveModule.setForeground(UITheme.NAVY_DARK);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightBox.setOpaque(false);

        JLabel lblDate = new JLabel("Fecha: " + DateTimeUtil.formatDateOnly(LocalDateTime.now()));
        lblDate.setFont(UITheme.FONT_SMALL);
        lblDate.setForeground(UITheme.TEXT_MUTED);

        JLabel lblRolePill = new JLabel("  " + usuarioActual.getRol().getNombreMostrar().toUpperCase() + "  ");
        lblRolePill.setOpaque(true);
        lblRolePill.setBackground(UITheme.INFO_BG);
        lblRolePill.setForeground(UITheme.PRIMARY_BLUE);
        lblRolePill.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        lblRolePill.setBorder(BorderFactory.createLineBorder(UITheme.INFO_BORDER, 1));

        StyledButton btnRefresh = new StyledButton("Actualizar", StyledButton.Variant.OUTLINE);
        btnRefresh.setPreferredSize(new Dimension(100, 30));
        btnRefresh.addActionListener(e -> refreshCurrentModule());

        rightBox.add(lblDate);
        rightBox.add(lblRolePill);
        rightBox.add(btnRefresh);

        topBar.add(lblActiveModule, BorderLayout.WEST);
        topBar.add(rightBox, BorderLayout.EAST);
        return topBar;
    }

    private void registerAuthorizedModules() {
        Rol rol = usuarioActual.getRol();

        DashboardPanel dashboard = new DashboardPanel(context.getMainController(), this::navigateTo);
        registerModule(MOD_DASHBOARD, dashboard);

        SeguimientoPanel seguimiento = new SeguimientoPanel(context.getSeguimientoController());
        registerModule(MOD_SEGUIMIENTO, seguimiento);

        if (rol == Rol.ADMINISTRADOR || rol == Rol.VENTANILLA) {
            registerModule(MOD_CLIENTES, new ClientesPanel(context.getClienteController(), rol == Rol.ADMINISTRADOR));
            registerModule(MOD_ENVIOS, new RegistroEnvioPanel(context.getEnvioController(), this));
        }

        if (rol == Rol.ADMINISTRADOR || rol == Rol.DESPACHO) {
            registerModule(MOD_DESPACHO, new DespachoPanel(context.getDespachoController()));
        }

        if (rol == Rol.ADMINISTRADOR) {
            registerModule(MOD_SUCURSALES, new SucursalesPanel(context.getSucursalController()));
            registerModule(MOD_RUTAS, new RutasPanel(context.getRutaController()));
            registerModule(MOD_TARIFAS, new TarifasPanel(context.getTarifaController()));
            registerModule(MOD_USUARIOS, new UsuariosPanel(context.getUsuarioController()));
        }
    }

    private void registerModule(String key, JPanel panel) {
        contentPanel.add(panel, key);
        if (panel instanceof RefreshablePanel) {
            modules.put(key, (RefreshablePanel) panel);
        }
    }

    public void navigateTo(String moduleKey) {
        if (!modules.containsKey(moduleKey)) {
            UITheme.showWarning(this, "Acceso restringido",
                    "Su rol no cuenta con permisos para acceder a este módulo.");
            return;
        }
        currentModuleKey = moduleKey;
        cardLayout.show(contentPanel, moduleKey);
        lblActiveModule.setText(moduleTitles.getOrDefault(moduleKey, "ExpressCargo"));

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(moduleKey);
            JButton btn = entry.getValue();
            btn.setBackground(active ? UITheme.PRIMARY_BLUE : UITheme.NAVY_DARK);
            btn.setForeground(active ? Color.WHITE : new Color(226, 232, 240));
            btn.setFont(active ? UITheme.FONT_BOLD.deriveFont(13f) : UITheme.FONT_REGULAR.deriveFont(13f));
            btn.setBorder(active
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, UITheme.ACCENT_GOLD),
                            BorderFactory.createEmptyBorder(0, 8, 0, 10))
                    : BorderFactory.createEmptyBorder(0, 12, 0, 10));
        }

        refreshCurrentModule();
    }

    private void refreshCurrentModule() {
        if (currentModuleKey != null && modules.containsKey(currentModuleKey)) {
            modules.get(currentModuleKey).refreshData();
        }
    }

    private void cerrarSesion() {
        if (UITheme.confirm(this, "Cerrar Sesión", "¿Desea cerrar la sesión actual?")) {
            context.getMainController().cerrarSesion();
            LoginFrame loginFrame = new LoginFrame(context);
            loginFrame.setVisible(true);
            dispose();
        }
    }
}
