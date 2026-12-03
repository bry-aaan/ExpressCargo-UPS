package ec.edu.ups.expresscargo.controller;

import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.CalculoTarifa;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.service.ClienteService;
import ec.edu.ups.expresscargo.service.EnvioService;
import ec.edu.ups.expresscargo.service.SucursalService;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class EnvioController {

    private final EnvioService envioService;
    private final ClienteService clienteService;
    private final SucursalService sucursalService;

    public EnvioController(EnvioService envioService, ClienteService clienteService,
            SucursalService sucursalService) {
        this.envioService = envioService;
        this.clienteService = clienteService;
        this.sucursalService = sucursalService;
    }

    public List<Cliente> listarClientesActivos() throws ExpressCargoException {
        return clienteService.listarActivos();
    }

    public List<Sucursal> listarSucursalesActivas() throws ExpressCargoException {
        return sucursalService.listarActivas();
    }

    public List<Envio> listarEnvios() throws ExpressCargoException {
        return envioService.listarTodos();
    }

    public CalculoTarifa calcularCosto(String codigoOrigen, String codigoDestino, String pesoTexto)
            throws ExpressCargoException {
        double peso = ValidationUtil.parsePositiveDouble(pesoTexto, "Peso (kg)");
        return envioService.calcularTarifaEnvio(codigoOrigen, codigoDestino, peso);
    }

    public Envio registrarEnvio(String cedulaRemitente, String cedulaDestinatario,
            String codigoOrigen, String codigoDestino, String descripcion, String pesoTexto)
            throws ExpressCargoException {
        double peso = ValidationUtil.parsePositiveDouble(pesoTexto, "Peso (kg)");
        return envioService.registrarEnvio(
                cedulaRemitente, cedulaDestinatario, codigoOrigen, codigoDestino, descripcion, peso);
    }

    public String resolverNombreCliente(String cedula) {
        try {
            return clienteService.buscarPorIdentificacion(cedula)
                    .map(c -> c.getNombreCompleto() + " (" + c.getIdentificacion() + ")")
                    .orElse(cedula);
        } catch (ExpressCargoException ex) {
            return cedula;
        }
    }

    public String resolverNombreSucursal(String codigo) {
        try {
            return sucursalService.buscarPorCodigo(codigo)
                    .map(s -> s.getNombre() + " - " + s.getCiudad())
                    .orElse(codigo);
        } catch (ExpressCargoException ex) {
            return codigo;
        }
    }
}
