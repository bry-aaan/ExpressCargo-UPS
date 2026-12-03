package ec.edu.ups.expresscargo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Configura el esquema tarifario (base y valor por kilogramo) asociado a una ruta.
 */
public class Tarifa extends EntidadBase {

    private String codigo;
    private String codigoRuta;
    private BigDecimal tarifaBase;
    private BigDecimal precioPorKg;
    private String descripcion;

    public Tarifa() {
        super();
    }

    public Tarifa(String codigo, String codigoRuta, BigDecimal tarifaBase, BigDecimal precioPorKg,
            String descripcion, LocalDateTime fechaCreacion, boolean activo) {
        super(codigo != null ? codigo.trim().toUpperCase() : null, fechaCreacion, activo);
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : null;
        this.codigoRuta = codigoRuta != null ? codigoRuta.trim().toUpperCase() : null;
        this.tarifaBase = tarifaBase;
        this.precioPorKg = precioPorKg;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        String normalized = codigo != null ? codigo.trim().toUpperCase() : null;
        this.codigo = normalized;
        setId(normalized);
    }

    public String getCodigoRuta() {
        return codigoRuta;
    }

    public void setCodigoRuta(String codigoRuta) {
        this.codigoRuta = codigoRuta != null ? codigoRuta.trim().toUpperCase() : null;
    }

    public BigDecimal getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(BigDecimal tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public BigDecimal getPrecioPorKg() {
        return precioPorKg;
    }

    public void setPrecioPorKg(BigDecimal precioPorKg) {
        this.precioPorKg = precioPorKg;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String getTipoEntidad() {
        return "Tarifa";
    }

    @Override
    public String getResumen() {
        return codigo + " [" + codigoRuta + "] Base $" + tarifaBase + " + $" + precioPorKg + "/kg";
    }

    @Override
    public String toString() {
        return getResumen();
    }
}
