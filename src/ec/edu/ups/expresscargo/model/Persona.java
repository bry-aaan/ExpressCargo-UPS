package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;

/**
 * Entidad abstracta que agrupa atributos comunes de personas del sistema.
 */
public abstract class Persona extends EntidadBase {

    private String identificacion;
    private String nombres;
    private String apellidos;
    private String telefono;

    protected Persona() {
        super();
    }

    protected Persona(String id, String identificacion, String nombres, String apellidos,
            String telefono, LocalDateTime fechaCreacion, boolean activo) {
        super(id, fechaCreacion, activo);
        this.identificacion = identificacion;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNombreCompleto() {
        String n = nombres != null ? nombres.trim() : "";
        String a = apellidos != null ? apellidos.trim() : "";
        return (n + " " + a).trim();
    }
}
