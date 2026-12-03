package ec.edu.ups.expresscargo.controller;

import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.service.ClienteService;
import ec.edu.ups.expresscargo.service.EnvioService;
import ec.edu.ups.expresscargo.service.SucursalService;

public class DespachoController {

    private final EnvioService envioService;
    private final ClienteService clienteService;
    private final SucursalService sucursalService;

    public DespachoController(EnvioService envioService, ClienteService clienteService,
            SucursalService sucursalService) {
        this.envioService = envioService;
        this.clienteService = clienteService;
        this.sucursalService = sucursalService;
    }

    public List<Envio> listarPendientes() throws ExpressCargoException {
        return envioService.listarPendientes();
    }

    public List<Envio> listarTodos() throws ExpressCargoException {
        return envioService.listarTodos();
    }

    public List<Envio> listarPorEstado(EstadoEnvio estado) throws ExpressCargoException {
        return envioService.listarPorEstado(estado);
    }

    public Envio actualizarEstado(String numeroGuia, EstadoEnvio nuevoEstado, String observacion)
            throws ExpressCargoException {
        return envioService.actualizarEstado(numeroGuia, nuevoEstado, observacion);
    }

    public String resolverNombreCliente(String cedula) {
        try {
            return clienteService.buscarPorIdentificacion(cedula)
                    .map(c -> c.getNombreCompleto())
                    .orElse(cedula);
        } catch (ExpressCargoException ex) {
            return cedula;
        }
    }

    public String resolverCiudadSucursal(String codigo) {
        try {
            return sucursalService.buscarPorCodigo(codigo)
                    .map(s -> s.getCiudad() + " (" + s.getCodigo() + ")")
                    .orElse(codigo);
        } catch (ExpressCargoException ex) {
            return codigo;
        }
    }
}
