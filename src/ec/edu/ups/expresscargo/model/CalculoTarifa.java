package ec.edu.ups.expresscargo.model;

import java.math.BigDecimal;

/**
 * Resultado detallado del cálculo centralizado de una tarifa de envío.
 */
public class CalculoTarifa {

    private final Ruta ruta;
    private final Tarifa tarifa;
    private final double pesoKg;
    private final BigDecimal tarifaBase;
    private final BigDecimal precioPorKg;
    private final BigDecimal costoPorPeso;
    private final BigDecimal costoTotal;

    public CalculoTarifa(Ruta ruta, Tarifa tarifa, double pesoKg,
            BigDecimal tarifaBase, BigDecimal precioPorKg,
            BigDecimal costoPorPeso, BigDecimal costoTotal) {
        this.ruta = ruta;
        this.tarifa = tarifa;
        this.pesoKg = pesoKg;
        this.tarifaBase = tarifaBase;
        this.precioPorKg = precioPorKg;
        this.costoPorPeso = costoPorPeso;
        this.costoTotal = costoTotal;
    }

    public Ruta getRuta() {
        return ruta;
    }

    public Tarifa getTarifa() {
        return tarifa;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public BigDecimal getTarifaBase() {
        return tarifaBase;
    }

    public BigDecimal getPrecioPorKg() {
        return precioPorKg;
    }

    public BigDecimal getCostoPorPeso() {
        return costoPorPeso;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }
}
