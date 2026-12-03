package ec.edu.ups.expresscargo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import ec.edu.ups.expresscargo.controller.AppContext;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.service.DataSeederService;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.components.LogoIconPanel;
import ec.edu.ups.expresscargo.view.components.StyledButton;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AppContext context;
    private final JTextField txtUsuario;
    private final JPasswordField txtPassword;
    private final JLabel lblError;

    public LoginFrame(AppContext context) {
        this.context = context;
        setTitle("ExpressCargo | Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 520);
        setMinimumSize(new Dimension(800, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel brandPanel = buildBrandPanel();

        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(Color.WHITE);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(30, 42, 30, 42));

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setPreferredSize(new Dimension(340, 390));

        JLabel lblWelcome = new JLabel("Bienvenido");
        lblWelcome.setFont(UITheme.FONT_TITLE.deriveFont(24f));
        lblWelcome.setForeground(UITheme.NAVY_DARK);
        lblWelcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblHint = new JLabel("Ingrese sus credenciales para acceder al sistema");
        lblHint.setFont(UITheme.FONT_SUBTITLE);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        lblHint.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblUser = UITheme.createFormLabel("Usuario");
        lblUser.setAlignmentX(LEFT_ALIGNMENT);

        txtUsuario = UITheme.createTextField(20);
        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUsuario.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblPass = UITheme.createFormLabel("Contraseña");
        lblPass.setAlignmentX(LEFT_ALIGNMENT);

        txtPassword = UITheme.createPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);

        char defaultEcho = txtPassword.getEchoChar();
        JCheckBox chkShowPass = new JCheckBox("Mostrar contraseña");
        chkShowPass.setBackground(Color.WHITE);
        chkShowPass.setForeground(UITheme.TEXT_SECONDARY);
        chkShowPass.setAlignmentX(LEFT_ALIGNMENT);
        chkShowPass.addActionListener(e ->
                txtPassword.setEchoChar(chkShowPass.isSelected() ? (char) 0 : defaultEcho));

        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        lblError.setForeground(UITheme.DANGER_RED);
        lblError.setAlignmentX(LEFT_ALIGNMENT);

        StyledButton btnLogin = new StyledButton("Iniciar Sesión", StyledButton.Variant.PRIMARY);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> ejecutarLogin());

        txtUsuario.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> ejecutarLogin());

        formBox.add(lblWelcome);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(lblHint);
        formBox.add(Box.createVerticalStrut(26));
        formBox.add(lblUser);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(txtUsuario);
        formBox.add(Box.createVerticalStrut(16));
        formBox.add(lblPass);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(txtPassword);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(chkShowPass);
        formBox.add(Box.createVerticalStrut(12));
        formBox.add(lblError);
        formBox.add(Box.createVerticalStrut(14));
        formBox.add(btnLogin);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 0);
        formWrapper.add(formBox, gbc);

        root.add(brandPanel, BorderLayout.WEST);
        root.add(formWrapper, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.NAVY_DARK);
        panel.setPreferredSize(new Dimension(350, 520));
        panel.setBorder(BorderFactory.createEmptyBorder(34, 30, 28, 30));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        LogoIconPanel logo = new LogoIconPanel(64);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("EXPRESSCARGO");
        lblTitle.setFont(UITheme.FONT_BRAND.deriveFont(26f));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTag = new JLabel("<html>Logística y Encomiendas Nacionales<br>Control centralizado de guías, tarifas y rutas</html>");
        lblTag.setFont(UITheme.FONT_SUBTITLE);
        lblTag.setForeground(new Color(203, 213, 225));
        lblTag.setAlignmentX(LEFT_ALIGNMENT);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(UITheme.ACCENT_GOLD);
        accentBar.setMaximumSize(new Dimension(70, 4));
        accentBar.setPreferredSize(new Dimension(70, 4));
        accentBar.setAlignmentX(LEFT_ALIGNMENT);

        top.add(logo);
        top.add(Box.createVerticalStrut(16));
        top.add(lblTitle);
        top.add(Box.createVerticalStrut(8));
        top.add(accentBar);
        top.add(Box.createVerticalStrut(14));
        top.add(lblTag);

        JPanel demoCard = new JPanel();
        demoCard.setBackground(UITheme.NAVY_MEDIUM);
        demoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(49, 84, 122), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        demoCard.setLayout(new BoxLayout(demoCard, BoxLayout.Y_AXIS));

        JLabel lblDemoTitle = new JLabel("CREDENCIALES INICIALES DE PRUEBA");
        lblDemoTitle.setFont(UITheme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        lblDemoTitle.setForeground(UITheme.ACCENT_GOLD);

        JLabel lblCreds = new JLabel("<html>"
                + "<b>Administrador:</b> " + DataSeederService.DEMO_ADMIN_USER + " / " + DataSeederService.DEMO_ADMIN_PASS + "<br>"
                + "<b>Ventanilla:</b> " + DataSeederService.DEMO_VENTANILLA_USER + " / " + DataSeederService.DEMO_VENTANILLA_PASS + "<br>"
                + "<b>Despacho:</b> " + DataSeederService.DEMO_DESPACHO_USER + " / " + DataSeederService.DEMO_DESPACHO_PASS
                + "</html>");
        lblCreds.setFont(UITheme.FONT_SMALL);
        lblCreds.setForeground(new Color(226, 232, 240));

        demoCard.add(lblDemoTitle);
        demoCard.add(Box.createVerticalStrut(6));
        demoCard.add(lblCreds);

        JLabel lblUps = new JLabel("Universidad Politécnica Salesiana • Programación Aplicada", SwingConstants.LEFT);
        lblUps.setFont(UITheme.FONT_SMALL);
        lblUps.setForeground(new Color(148, 163, 184));
        lblUps.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(demoCard, BorderLayout.CENTER);
        bottom.add(lblUps, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void ejecutarLogin() {
        String user = txtUsuario.getText();
        String pass = new String(txtPassword.getPassword());
        lblError.setText(" ");

        try {
            Usuario autenticado = context.getLoginController().iniciarSesion(user, pass);
            MainFrame mainFrame = new MainFrame(context, autenticado);
            mainFrame.setVisible(true);
            dispose();
        } catch (ExpressCargoException ex) {
            lblError.setText("<html>" + ex.getMessage() + "</html>");
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }
}
