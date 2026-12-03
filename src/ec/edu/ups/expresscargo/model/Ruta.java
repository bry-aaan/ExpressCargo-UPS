package ec.edu.ups.expresscargo.model;

import java.time.LocalDateTime;

/**
 * Define una ruta de transporte entre una sucursal de origen y una de destino.
 */
public class Ruta extends EntidadBase {

    private String codigo;
    private String codigoSucursalOrigen;
    private String codigoSucursalDestino;
    private double distanciaKm;
    private int tiempoEstimadoHoras;

    public Ruta() {
        super();
    }

    public Ruta(String codigo, String codigoSucursalOrigen, String codigoSucursalDestino,
            double distanciaKm, int tiempoEstimadoHoras, LocalDateTime fechaCreacion, boolean activo) {
        super(codigo != null ? codigo.trim().toUpperCase() : null, fechaCreacion, activo);
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : null;
        this.codigoSucursalOrigen = codigoSucursalOrigen != null ? codigoSucursalOrigen.trim().toUpperCase() : null;
        this.codigoSucursalDestino = codigoSucursalDestino != null ? codigoSucursalDestino.trim().toUpperCase() : null;
        this.distanciaKm = distanciaKm;
        this.tiempoEstimadoHoras = tiempoEstimadoHoras;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        String normalized = codigo != null ? codigo.trim().toUpperCase() : null;
        this.codigo = normalized;
        setId(normalized);
    }

    public String getCodigoSucursalOrigen() {
        return codigoSucursalOrigen;
    }

    public void setCodigoSucursalOrigen(String codigoSucursalOrigen) {
        this.codigoSucursalOrigen = codigoSucursalOrigen != null ? codigoSucursalOrigen.trim().toUpperCase() : null;
    }

    public String getCodigoSucursalDestino() {
        return codigoSucursalDestino;
    }

    public void setCodigoSucursalDestino(String codigoSucursalDestino) {
        this.codigoSucursalDestino = codigoSucursalDestino != null ? codigoSucursalDestino.trim().toUpperCase() : null;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public int getTiempoEstimadoHoras() {
        return tiempoEstimadoHoras;
    }

    public void setTiempoEstimadoHoras(int tiempoEstimadoHoras) {
        this.tiempoEstimadoHoras = tiempoEstimadoHoras;
    }

    @Override
    public String getTipoEntidad() {
        return "Ruta";
    }

    @Override
    public String getResumen() {
        return codigo + ": " + codigoSucursalOrigen + " -> " + codigoSucursalDestino;
    }

    @Override
    public String toString() {
        return codigo + " (" + codigoSucursalOrigen + " -> " + codigoSucursalDestino + ")";
    }
}
