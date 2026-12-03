package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Clase abstracta base para las entidades principales de ExpressCargo.
 */
public abstract class EntidadBase implements Identificable<String> {

    private String id;
    private LocalDateTime fechaCreacion;
    private boolean activo;

    protected EntidadBase() {
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
    }

    protected EntidadBase(String id, LocalDateTime fechaCreacion, boolean activo) {
        this.id = id;
        this.fechaCreacion = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
        this.activo = activo;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public abstract String getTipoEntidad();

    public abstract String getResumen();

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EntidadBase that = (EntidadBase) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
