package ec.edu.ups.expresscargo.model;

/**
 * Ciclo de vida estricto de un envío en ExpressCargo.
 */
public enum EstadoEnvio {

    RECIBIDO("RECIBIDO", 1),
    EN_TRANSITO("EN TRÁNSITO", 2),
    EN_DESTINO("EN DESTINO", 3),
    ENTREGADO("ENTREGADO", 4);

    private final String etiqueta;
    private final int orden;

    EstadoEnvio(String etiqueta, int orden) {
        this.etiqueta = etiqueta;
        this.orden = orden;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getOrden() {
        return orden;
    }

    public EstadoEnvio siguiente() {
        switch (this) {
            case RECIBIDO:
                return EN_TRANSITO;
            case EN_TRANSITO:
                return EN_DESTINO;
            case EN_DESTINO:
                return ENTREGADO;
            case ENTREGADO:
            default:
                return null;
        }
    }

    public boolean puedeTransicionarA(EstadoEnvio destino) {
        return destino != null && destino == siguiente();
    }

    public boolean esFinal() {
        return this == ENTREGADO;
    }

    public static EstadoEnvio fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("El estado del envío no puede ser nulo.");
        }
        String normalized = value.trim().toUpperCase();
        for (EstadoEnvio estado : values()) {
            if (estado.name().equals(normalized) || estado.etiqueta.equalsIgnoreCase(normalized)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de envío no reconocido: " + value);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
