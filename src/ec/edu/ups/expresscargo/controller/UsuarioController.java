package ec.edu.ups.expresscargo.controller;

import java.time.LocalDateTime;
import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.service.UsuarioService;

public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public List<Usuario> listarUsuarios() throws ExpressCargoException {
        return usuarioService.listarTodos();
    }

    public void registrarUsuario(String username, String password, Rol rol, String identificacion,
            String nombres, String apellidos, String telefono, String correo, boolean activo)
            throws ExpressCargoException {
        Usuario u = new Usuario(username, password, rol, identificacion, nombres, apellidos,
                telefono, correo, LocalDateTime.now(), activo);
        usuarioService.registrar(u);
    }

    public void actualizarUsuario(String username, String password, Rol rol, String identificacion,
            String nombres, String apellidos, String telefono, String correo, boolean activo)
            throws ExpressCargoException {
        Usuario u = new Usuario(username, password, rol, identificacion, nombres, apellidos,
                telefono, correo, LocalDateTime.now(), activo);
        usuarioService.actualizar(u);
    }

    public void eliminarUsuario(String username) throws ExpressCargoException {
        usuarioService.eliminar(username);
    }
}
