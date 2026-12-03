package ec.edu.ups.expresscargo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ec.edu.ups.expresscargo.exception.BusinessRuleException;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.exception.ValidationException;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class UsuarioService {

    private final GenericRepository<Usuario, String> usuarioRepository;
    private final AuthService authService;

    public UsuarioService(GenericRepository<Usuario, String> usuarioRepository, AuthService authService) {
        this.usuarioRepository = usuarioRepository;
        this.authService = authService;
    }

    public List<Usuario> listarTodos() throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorUsername(String username) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return usuarioRepository.findById(username.trim().toLowerCase());
    }

    public void registrar(Usuario usuario) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarUsuario(usuario);

        if (usuarioRepository.existsById(usuario.getUsername())) {
            throw new BusinessRuleException("Ya existe un usuario registrado con el nombre: " + usuario.getUsername());
        }
        if (usuario.getFechaCreacion() == null) {
            usuario.setFechaCreacion(LocalDateTime.now());
        }
        usuarioRepository.save(usuario);
    }

    public void actualizar(Usuario usuario) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarUsuario(usuario);

        Optional<Usuario> existenteOpt = usuarioRepository.findById(usuario.getUsername());
        if (!existenteOpt.isPresent()) {
            throw new BusinessRuleException("No se encontró el usuario: " + usuario.getUsername());
        }

        Usuario actualSesion = authService.getUsuarioActual();
        if (actualSesion != null && actualSesion.getUsername().equalsIgnoreCase(usuario.getUsername())) {
            if (!usuario.isActivo()) {
                throw new BusinessRuleException("No puede desactivar su propia cuenta en sesión.");
            }
            if (usuario.getRol() != Rol.ADMINISTRADOR) {
                throw new BusinessRuleException("No puede cambiar su propio rol de Administrador mientras está en sesión.");
            }
        }

        usuario.setFechaCreacion(existenteOpt.get().getFechaCreacion());
        usuarioRepository.update(usuario);
    }

    public void eliminar(String username) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        String cleanUser = ValidationUtil.requireNotBlank(username, "Usuario").toLowerCase();

        Usuario actualSesion = authService.getUsuarioActual();
        if (actualSesion != null && actualSesion.getUsername().equalsIgnoreCase(cleanUser)) {
            throw new BusinessRuleException("No puede eliminar el usuario que tiene la sesión activa.");
        }
        if (!usuarioRepository.deleteById(cleanUser)) {
            throw new BusinessRuleException("No se encontró el usuario a eliminar: " + cleanUser);
        }
    }

    private void validarUsuario(Usuario u) throws ValidationException {
        if (u == null) {
            throw new ValidationException("Los datos del usuario son obligatorios.");
        }
        u.setUsername(ValidationUtil.validateUsername(u.getUsername()));
        u.setPassword(ValidationUtil.validatePassword(u.getPassword()));
        if (u.getRol() == null) {
            throw new ValidationException("Debe seleccionar un rol válido para el usuario.");
        }
        u.setIdentificacion(ValidationUtil.validateIdentificacion(u.getIdentificacion()));
        u.setNombres(ValidationUtil.requireNotBlank(u.getNombres(), "Nombres"));
        u.setApellidos(ValidationUtil.requireNotBlank(u.getApellidos(), "Apellidos"));
        u.setTelefono(ValidationUtil.validateTelefono(u.getTelefono()));
        u.setCorreo(ValidationUtil.validateEmail(u.getCorreo()));
    }
}
