package ec.edu.ups.expresscargo.controller;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.service.AuthService;

public class LoginController {

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    public Usuario iniciarSesion(String username, String password) throws ExpressCargoException {
        return authService.login(username, password);
    }

    public void cerrarSesion() {
        authService.logout();
    }

    public Usuario getUsuarioActual() {
        return authService.getUsuarioActual();
    }
}
