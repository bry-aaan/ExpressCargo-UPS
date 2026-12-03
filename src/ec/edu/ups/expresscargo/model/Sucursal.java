package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;

/**
 * Representa una agencia o sucursal física de ExpressCargo.
 */
public class Sucursal extends EntidadBase {

    private String codigo;
    private String nombre;
    private String ciudad;
    private String direccion;
    private String telefono;

    public Sucursal() {
        super();
    }

    public Sucursal(String codigo, String nombre, String ciudad, String direccion,
            String telefono, LocalDateTime fechaCreacion, boolean activo) {
        super(codigo != null ? codigo.trim().toUpperCase() : null, fechaCreacion, activo);
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : null;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        String normalized = codigo != null ? codigo.trim().toUpperCase() : null;
        this.codigo = normalized;
        setId(normalized);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String getTipoEntidad() {
        return "Sucursal";
    }

    @Override
    public String getResumen() {
        return codigo + " - " + nombre + " (" + ciudad + ")";
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + ciudad + ")";
    }
}
