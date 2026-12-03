package ec.edu.ups.expresscargo;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import ec.edu.ups.expresscargo.controller.AppContext;
import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.util.UITheme;
import ec.edu.ups.expresscargo.view.LoginFrame;

public class Main {

    public static void main(String[] args) {
        UITheme.applyGlobalDefaults();

        SwingUtilities.invokeLater(() -> {
            try {
                AppContext context = new AppContext();
                LoginFrame loginFrame = new LoginFrame(context);
                loginFrame.setVisible(true);
            } catch (PersistenceException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "No se pudo inicializar el almacenamiento de datos de ExpressCargo:\n" + ex.getMessage(),
                        "Error de Inicialización",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
