package ec.edu.ups.expresscargo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entidad principal que representa una encomienda registrada con su guía e historial.
 */
public class Envio extends EntidadBase {

    private String numeroGuia;
    private String cedulaRemitente;
    private String cedulaDestinatario;
    private String codigoSucursalOrigen;
    private String codigoSucursalDestino;
    private String codigoRuta;
    private String descripcionPaquete;
    private double pesoKg;
    private BigDecimal tarifaBaseAplicada;
    private BigDecimal precioPorKgAplicado;
    private BigDecimal costoTotal;
    private EstadoEnvio estadoActual;
    private LocalDateTime fechaRegistro;
    private String usuarioRegistro;
    private final List<MovimientoEnvio> historial;

    public Envio() {
        super();
        this.historial = new ArrayList<>();
        this.fechaRegistro = LocalDateTime.now();
        this.estadoActual = EstadoEnvio.RECIBIDO;
    }

    public Envio(String numeroGuia, String cedulaRemitente, String cedulaDestinatario,
            String codigoSucursalOrigen, String codigoSucursalDestino, String codigoRuta,
            String descripcionPaquete, double pesoKg, BigDecimal tarifaBaseAplicada,
            BigDecimal precioPorKgAplicado, BigDecimal costoTotal, EstadoEnvio estadoActual,
            LocalDateTime fechaRegistro, String usuarioRegistro, List<MovimientoEnvio> historial) {
        super(numeroGuia != null ? numeroGuia.trim().toUpperCase() : null, fechaRegistro, true);
        this.numeroGuia = numeroGuia != null ? numeroGuia.trim().toUpperCase() : null;
        this.cedulaRemitente = cedulaRemitente;
        this.cedulaDestinatario = cedulaDestinatario;
        this.codigoSucursalOrigen = codigoSucursalOrigen;
        this.codigoSucursalDestino = codigoSucursalDestino;
        this.codigoRuta = codigoRuta;
        this.descripcionPaquete = descripcionPaquete;
        this.pesoKg = pesoKg;
        this.tarifaBaseAplicada = tarifaBaseAplicada;
        this.precioPorKgAplicado = precioPorKgAplicado;
        this.costoTotal = costoTotal;
        this.estadoActual = estadoActual != null ? estadoActual : EstadoEnvio.RECIBIDO;
        this.fechaRegistro = fechaRegistro != null ? fechaRegistro : LocalDateTime.now();
        this.usuarioRegistro = usuarioRegistro;
        this.historial = new ArrayList<>();
        if (historial != null) {
            this.historial.addAll(historial);
        }
    }

    public String getNumeroGuia() {
        return numeroGuia;
    }

    public void setNumeroGuia(String numeroGuia) {
        String normalized = numeroGuia != null ? numeroGuia.trim().toUpperCase() : null;
        this.numeroGuia = normalized;
        setId(normalized);
    }

    public String getCedulaRemitente() {
        return cedulaRemitente;
    }

    public void setCedulaRemitente(String cedulaRemitente) {
        this.cedulaRemitente = cedulaRemitente;
    }

    public String getCedulaDestinatario() {
        return cedulaDestinatario;
    }

    public void setCedulaDestinatario(String cedulaDestinatario) {
        this.cedulaDestinatario = cedulaDestinatario;
    }

    public String getCodigoSucursalOrigen() {
        return codigoSucursalOrigen;
    }

    public void setCodigoSucursalOrigen(String codigoSucursalOrigen) {
        this.codigoSucursalOrigen = codigoSucursalOrigen;
    }

    public String getCodigoSucursalDestino() {
        return codigoSucursalDestino;
    }

    public void setCodigoSucursalDestino(String codigoSucursalDestino) {
        this.codigoSucursalDestino = codigoSucursalDestino;
    }

    public String getCodigoRuta() {
        return codigoRuta;
    }

    public void setCodigoRuta(String codigoRuta) {
        this.codigoRuta = codigoRuta;
    }

    public String getDescripcionPaquete() {
        return descripcionPaquete;
    }

    public void setDescripcionPaquete(String descripcionPaquete) {
        this.descripcionPaquete = descripcionPaquete;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public BigDecimal getTarifaBaseAplicada() {
        return tarifaBaseAplicada;
    }

    public void setTarifaBaseAplicada(BigDecimal tarifaBaseAplicada) {
        this.tarifaBaseAplicada = tarifaBaseAplicada;
    }

    public BigDecimal getPrecioPorKgAplicado() {
        return precioPorKgAplicado;
    }

    public void setPrecioPorKgAplicado(BigDecimal precioPorKgAplicado) {
        this.precioPorKgAplicado = precioPorKgAplicado;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(BigDecimal costoTotal) {
        this.costoTotal = costoTotal;
    }

    public EstadoEnvio getEstadoActual() {
        return estadoActual;
    }

    public void setEstadoActual(EstadoEnvio estadoActual) {
        this.estadoActual = estadoActual;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getUsuarioRegistro() {
        return usuarioRegistro;
    }

    public void setUsuarioRegistro(String usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }

    public List<MovimientoEnvio> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    public void agregarMovimiento(MovimientoEnvio movimiento) {
        if (movimiento != null) {
            this.historial.add(movimiento);
        }
    }

    @Override
    public String getTipoEntidad() {
        return "Envío";
    }

    @Override
    public String getResumen() {
        return numeroGuia + " [" + estadoActual.getEtiqueta() + "] - $" + costoTotal;
    }
}
