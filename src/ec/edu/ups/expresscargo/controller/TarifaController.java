package ec.edu.ups.expresscargo.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.CalculoTarifa;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.service.RutaService;
import ec.edu.ups.expresscargo.service.TarifaService;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class TarifaController {

    private final TarifaService tarifaService;
    private final RutaService rutaService;

    public TarifaController(TarifaService tarifaService, RutaService rutaService) {
        this.tarifaService = tarifaService;
        this.rutaService = rutaService;
    }

    public List<Tarifa> listarTarifas() throws ExpressCargoException {
        return tarifaService.listarTodas();
    }

    public List<Ruta> listarRutasActivas() throws ExpressCargoException {
        return rutaService.listarActivas();
    }

    public String resolverResumenRuta(String codigoRuta) {
        try {
            return rutaService.buscarPorCodigo(codigoRuta)
                    .map(Ruta::toString)
                    .orElse(codigoRuta);
        } catch (ExpressCargoException ex) {
            return codigoRuta;
        }
    }

    public void registrarTarifa(String codigo, String codigoRuta, String tarifaBaseTexto,
            String precioKgTexto, String descripcion, boolean activo) throws ExpressCargoException {
        BigDecimal base = ValidationUtil.parseNonNegativeBigDecimal(tarifaBaseTexto, "Tarifa base");
        BigDecimal porKg = ValidationUtil.parsePositiveBigDecimal(precioKgTexto, "Precio por kg");
        Tarifa t = new Tarifa(codigo, codigoRuta, base, porKg, descripcion, LocalDateTime.now(), activo);
        tarifaService.registrar(t);
    }

    public void actualizarTarifa(String codigo, String codigoRuta, String tarifaBaseTexto,
            String precioKgTexto, String descripcion, boolean activo) throws ExpressCargoException {
        BigDecimal base = ValidationUtil.parseNonNegativeBigDecimal(tarifaBaseTexto, "Tarifa base");
        BigDecimal porKg = ValidationUtil.parsePositiveBigDecimal(precioKgTexto, "Precio por kg");
        Tarifa t = new Tarifa(codigo, codigoRuta, base, porKg, descripcion, LocalDateTime.now(), activo);
        tarifaService.actualizar(t);
    }

    public void eliminarTarifa(String codigo) throws ExpressCargoException {
        tarifaService.eliminar(codigo);
    }

    public CalculoTarifa simularCalculo(String codigoRuta, String pesoTexto) throws ExpressCargoException {
        double peso = ValidationUtil.parsePositiveDouble(pesoTexto, "Peso de prueba (kg)");
        return tarifaService.calcularParaCodigoRuta(codigoRuta, peso);
    }
}
