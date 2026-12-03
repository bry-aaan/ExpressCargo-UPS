package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;

/**
 * Registro histórico inmutable de cada cambio de estado de un envío.
 */
public class MovimientoEnvio {

    private final LocalDateTime fechaHora;
    private final EstadoEnvio estado;
    private final String usuarioResponsable;
    private final String observacion;

    public MovimientoEnvio(LocalDateTime fechaHora, EstadoEnvio estado,
            String usuarioResponsable, String observacion) {
        this.fechaHora = fechaHora != null ? fechaHora : LocalDateTime.now();
        this.estado = estado;
        this.usuarioResponsable = usuarioResponsable != null ? usuarioResponsable : "sistema";
        this.observacion = observacion != null ? observacion.trim() : "";
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoEnvio getEstado() {
        return estado;
    }

    public String getUsuarioResponsable() {
        return usuarioResponsable;
    }

    public String getObservacion() {
        return observacion;
    }
}
