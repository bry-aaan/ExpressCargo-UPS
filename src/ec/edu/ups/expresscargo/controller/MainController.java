package ec.edu.ups.expresscargo.controller;

import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.service.AuthService;
import ec.edu.ups.expresscargo.service.ClienteService;
import ec.edu.ups.expresscargo.service.EnvioService;
import ec.edu.ups.expresscargo.service.SucursalService;

public class MainController {

    private final AuthService authService;
    private final EnvioService envioService;
    private final ClienteService clienteService;
    private final SucursalService sucursalService;

    public MainController(AuthService authService, EnvioService envioService,
            ClienteService clienteService, SucursalService sucursalService) {
        this.authService = authService;
        this.envioService = envioService;
        this.clienteService = clienteService;
        this.sucursalService = sucursalService;
    }

    public Usuario getUsuarioActual() {
        return authService.getUsuarioActual();
    }

    public boolean tieneRol(Rol... roles) {
        return authService.tieneRol(roles);
    }

    public void cerrarSesion() {
        authService.logout();
    }

    public int getTotalEnvios() throws ExpressCargoException {
        return envioService.contarTotal();
    }

    public int getEnviosPendientes() throws ExpressCargoException {
        return envioService.contarPendientes();
    }

    public int getEnviosEntregados() throws ExpressCargoException {
        return envioService.contarEntregados();
    }

    public int getEnviosEnTransito() throws ExpressCargoException {
        return envioService.contarPorEstado(EstadoEnvio.EN_TRANSITO);
    }

    public int getTotalClientes() throws ExpressCargoException {
        return clienteService.listarTodos().size();
    }

    public int getTotalSucursalesActivas() throws ExpressCargoException {
        return sucursalService.listarActivas().size();
    }

    public List<Envio> getEnviosRecientes() throws ExpressCargoException {
        return envioService.listarTodos();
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

    public String resolverNombreSucursal(String codigo) {
        try {
            return sucursalService.buscarPorCodigo(codigo)
                    .map(s -> s.getCiudad() + " (" + s.getCodigo() + ")")
                    .orElse(codigo);
        } catch (ExpressCargoException ex) {
            return codigo;
        }
    }
}
