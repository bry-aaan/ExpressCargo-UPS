package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;

/**
 * Representa un usuario autenticable del sistema con rol asignado.
 */
public class Usuario extends Persona {

    private String username;
    private String password;
    private Rol rol;
    private String correo;

    public Usuario() {
        super();
    }

    public Usuario(String username, String password, Rol rol, String identificacion,
            String nombres, String apellidos, String telefono, String correo,
            LocalDateTime fechaCreacion, boolean activo) {
        super(username != null ? username.trim().toLowerCase() : null,
                identificacion, nombres, apellidos, telefono, fechaCreacion, activo);
        this.username = username != null ? username.trim().toLowerCase() : null;
        this.password = password;
        this.rol = rol;
        this.correo = correo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        String normalized = username != null ? username.trim().toLowerCase() : null;
        this.username = normalized;
        setId(normalized);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String getTipoEntidad() {
        return "Usuario";
    }

    @Override
    public String getResumen() {
        String rolTexto = rol != null ? rol.getNombreMostrar() : "Sin rol";
        return username + " - " + getNombreCompleto() + " (" + rolTexto + ")";
    }

    @Override
    public String toString() {
        return getResumen();
    }
}
