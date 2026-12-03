package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;

/**
 * Representa a un cliente que puede actuar como remitente o destinatario.
 */
public class Cliente extends Persona {

    private String direccion;
    private String ciudad;
    private String correo;

    public Cliente() {
        super();
    }

    public Cliente(String identificacion, String nombres, String apellidos, String telefono,
            String direccion, String ciudad, String correo, LocalDateTime fechaCreacion, boolean activo) {
        super(identificacion != null ? identificacion.trim() : null,
                identificacion != null ? identificacion.trim() : null,
                nombres, apellidos, telefono, fechaCreacion, activo);
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.correo = correo;
    }

    @Override
    public void setIdentificacion(String identificacion) {
        String normalized = identificacion != null ? identificacion.trim() : null;
        super.setIdentificacion(normalized);
        setId(normalized);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String getTipoEntidad() {
        return "Cliente";
    }

    @Override
    public String getResumen() {
        return getIdentificacion() + " - " + getNombreCompleto() + " (" + ciudad + ")";
    }

    @Override
    public String toString() {
        return getIdentificacion() + " - " + getNombreCompleto();
    }
}
