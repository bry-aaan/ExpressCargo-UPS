package ec.edu.ups.expresscargo.controller;

import java.time.LocalDateTime;
import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.service.RutaService;
import ec.edu.ups.expresscargo.service.SucursalService;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class RutaController {

    private final RutaService rutaService;
    private final SucursalService sucursalService;

    public RutaController(RutaService rutaService, SucursalService sucursalService) {
        this.rutaService = rutaService;
        this.sucursalService = sucursalService;
    }

    public List<Ruta> listarRutas() throws ExpressCargoException {
        return rutaService.listarTodas();
    }

    public List<Sucursal> listarSucursalesActivas() throws ExpressCargoException {
        return sucursalService.listarActivas();
    }

    public String resolverSucursal(String codigo) {
        try {
            return sucursalService.buscarPorCodigo(codigo)
                    .map(s -> s.getCodigo() + " - " + s.getCiudad())
                    .orElse(codigo);
        } catch (ExpressCargoException ex) {
            return codigo;
        }
    }

    public void registrarRuta(String codigo, String codigoOrigen, String codigoDestino,
            String distanciaTexto, String tiempoTexto, boolean activo) throws ExpressCargoException {
        double distancia = ValidationUtil.parsePositiveDouble(distanciaTexto, "Distancia (km)");
        int horas = ValidationUtil.parsePositiveInt(tiempoTexto, "Tiempo estimado (h)");
        Ruta r = new Ruta(codigo, codigoOrigen, codigoDestino, distancia, horas, LocalDateTime.now(), activo);
        rutaService.registrar(r);
    }

    public void actualizarRuta(String codigo, String codigoOrigen, String codigoDestino,
            String distanciaTexto, String tiempoTexto, boolean activo) throws ExpressCargoException {
        double distancia = ValidationUtil.parsePositiveDouble(distanciaTexto, "Distancia (km)");
        int horas = ValidationUtil.parsePositiveInt(tiempoTexto, "Tiempo estimado (h)");
        Ruta r = new Ruta(codigo, codigoOrigen, codigoDestino, distancia, horas, LocalDateTime.now(), activo);
        rutaService.actualizar(r);
    }

    public void eliminarRuta(String codigo) throws ExpressCargoException {
        rutaService.eliminar(codigo);
    }
}
