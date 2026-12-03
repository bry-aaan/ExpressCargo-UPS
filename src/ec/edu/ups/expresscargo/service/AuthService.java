package ec.edu.ups.expresscargo.service;

import java.util.Arrays;
import java.util.Optional;

import ec.edu.ups.expresscargo.exception.AuthorizationException;
import ec.edu.ups.expresscargo.exception.BusinessRuleException;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class AuthService {

    private final GenericRepository<Usuario, String> usuarioRepository;
    private Usuario usuarioActual;

    public AuthService(GenericRepository<Usuario, String> usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario login(String username, String password) throws ExpressCargoException {
        String cleanUser = ValidationUtil.requireNotBlank(username, "Usuario").toLowerCase();
        String cleanPass = ValidationUtil.requireNotBlank(password, "Contraseña");

        Optional<Usuario> found = usuarioRepository.findById(cleanUser);
        if (!found.isPresent()) {
            throw new BusinessRuleException("Credenciales incorrectas. Verifique su usuario y contraseña.");
        }

        Usuario usuario = found.get();
        if (!usuario.isActivo()) {
            throw new BusinessRuleException("La cuenta de usuario se encuentra inactiva. Contacte al administrador.");
        }
        if (!cleanPass.equals(usuario.getPassword())) {
            throw new BusinessRuleException("Credenciales incorrectas. Verifique su usuario y contraseña.");
        }

        this.usuarioActual = usuario;
        return usuario;
    }

    public void logout() {
        this.usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean isAuthenticated() {
        return usuarioActual != null;
    }

    public boolean tieneRol(Rol... rolesPermitidos) {
        if (usuarioActual == null || usuarioActual.getRol() == null) {
            return false;
        }
        return Arrays.asList(rolesPermitidos).contains(usuarioActual.getRol());
    }

    public void requireAuthenticated() throws AuthorizationException {
        if (usuarioActual == null) {
            throw new AuthorizationException("Debe iniciar sesión para realizar esta operación.");
        }
    }

    public void requireRole(Rol... rolesPermitidos) throws AuthorizationException {
        requireAuthenticated();
        if (!tieneRol(rolesPermitidos)) {
            throw new AuthorizationException(
                    "Acceso denegado: el rol '" + usuarioActual.getRol().getNombreMostrar()
                            + "' no tiene permisos para realizar esta acción.");
        }
    }
}
