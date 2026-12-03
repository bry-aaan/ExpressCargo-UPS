package ec.edu.ups.expresscargo.controller;

import java.util.List;
import java.util.Optional;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.service.ClienteService;
import ec.edu.ups.expresscargo.service.EnvioService;
import ec.edu.ups.expresscargo.service.SucursalService;

public class SeguimientoController {

    private final EnvioService envioService;
    private final ClienteService clienteService;
    private final SucursalService sucursalService;

    public SeguimientoController(EnvioService envioService, ClienteService clienteService,
            SucursalService sucursalService) {
        this.envioService = envioService;
        this.clienteService = clienteService;
        this.sucursalService = sucursalService;
    }

    public Optional<Envio> consultarPorGuia(String numeroGuia) throws ExpressCargoException {
        return envioService.buscarPorGuia(numeroGuia);
    }

    public List<Envio> listarTodosEnvios() throws ExpressCargoException {
        return envioService.listarTodos();
    }

    public String resolverCliente(String cedula) {
        try {
            return clienteService.buscarPorIdentificacion(cedula)
                    .map(c -> c.getNombreCompleto() + " | ID: " + c.getIdentificacion() + " | Tel: " + c.getTelefono())
                    .orElse(cedula);
        } catch (ExpressCargoException ex) {
            return cedula;
        }
    }

    public String resolverSucursal(String codigo) {
        try {
            return sucursalService.buscarPorCodigo(codigo)
                    .map(s -> s.getNombre() + " (" + s.getCiudad() + ")")
                    .orElse(codigo);
        } catch (ExpressCargoException ex) {
            return codigo;
        }
    }
}
