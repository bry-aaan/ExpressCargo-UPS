package ec.edu.ups.expresscargo.controller;

import java.nio.file.Path;
import java.nio.file.Paths;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.repository.FileGenericRepository;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.repository.SequenceRepository;
import ec.edu.ups.expresscargo.repository.mappers.ClienteMapper;
import ec.edu.ups.expresscargo.repository.mappers.EnvioMapper;
import ec.edu.ups.expresscargo.repository.mappers.RutaMapper;
import ec.edu.ups.expresscargo.repository.mappers.SucursalMapper;
import ec.edu.ups.expresscargo.repository.mappers.TarifaMapper;
import ec.edu.ups.expresscargo.repository.mappers.UsuarioMapper;
import ec.edu.ups.expresscargo.service.AuthService;
import ec.edu.ups.expresscargo.service.ClienteService;
import ec.edu.ups.expresscargo.service.DataSeederService;
import ec.edu.ups.expresscargo.service.EnvioService;
import ec.edu.ups.expresscargo.service.RutaService;
import ec.edu.ups.expresscargo.service.SucursalService;
import ec.edu.ups.expresscargo.service.TarifaService;
import ec.edu.ups.expresscargo.service.UsuarioService;

public class AppContext {

    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final ClienteService clienteService;
    private final SucursalService sucursalService;
    private final RutaService rutaService;
    private final TarifaService tarifaService;
    private final EnvioService envioService;

    private final LoginController loginController;
    private final MainController mainController;
    private final UsuarioController usuarioController;
    private final ClienteController clienteController;
    private final SucursalController sucursalController;
    private final RutaController rutaController;
    private final TarifaController tarifaController;
    private final EnvioController envioController;
    private final SeguimientoController seguimientoController;
    private final DespachoController despachoController;

    public AppContext() throws PersistenceException {
        this(Paths.get("data"));
    }

    public AppContext(Path dataDir) throws PersistenceException {
        GenericRepository<Usuario, String> usuarioRepo =
                new FileGenericRepository<>(dataDir.resolve("usuarios.txt"), new UsuarioMapper());
        GenericRepository<Cliente, String> clienteRepo =
                new FileGenericRepository<>(dataDir.resolve("clientes.txt"), new ClienteMapper());
        GenericRepository<Sucursal, String> sucursalRepo =
                new FileGenericRepository<>(dataDir.resolve("sucursales.txt"), new SucursalMapper());
        GenericRepository<Ruta, String> rutaRepo =
                new FileGenericRepository<>(dataDir.resolve("rutas.txt"), new RutaMapper());
        GenericRepository<Tarifa, String> tarifaRepo =
                new FileGenericRepository<>(dataDir.resolve("tarifas.txt"), new TarifaMapper());
        GenericRepository<Envio, String> envioRepo =
                new FileGenericRepository<>(dataDir.resolve("envios.txt"), new EnvioMapper());
        SequenceRepository sequenceRepo =
                new SequenceRepository(dataDir.resolve("secuencia_guias.txt"));

        DataSeederService seeder = new DataSeederService(
                usuarioRepo, clienteRepo, sucursalRepo, rutaRepo, tarifaRepo, envioRepo, sequenceRepo);
        seeder.seedIfEmpty();

        this.authService = new AuthService(usuarioRepo);
        this.usuarioService = new UsuarioService(usuarioRepo, authService);
        this.clienteService = new ClienteService(clienteRepo, envioRepo, authService);
        this.sucursalService = new SucursalService(sucursalRepo, rutaRepo, authService);
        this.rutaService = new RutaService(rutaRepo, sucursalRepo, tarifaRepo, authService);
        this.tarifaService = new TarifaService(tarifaRepo, rutaService, authService);
        this.envioService = new EnvioService(
                envioRepo, sequenceRepo, clienteService, sucursalService, tarifaService, authService);

        this.loginController = new LoginController(authService);
        this.mainController = new MainController(authService, envioService, clienteService, sucursalService);
        this.usuarioController = new UsuarioController(usuarioService);
        this.clienteController = new ClienteController(clienteService);
        this.sucursalController = new SucursalController(sucursalService);
        this.rutaController = new RutaController(rutaService, sucursalService);
        this.tarifaController = new TarifaController(tarifaService, rutaService);
        this.envioController = new EnvioController(envioService, clienteService, sucursalService);
        this.seguimientoController = new SeguimientoController(envioService, clienteService, sucursalService);
        this.despachoController = new DespachoController(envioService, clienteService, sucursalService);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public LoginController getLoginController() {
        return loginController;
    }

    public MainController getMainController() {
        return mainController;
    }

    public UsuarioController getUsuarioController() {
        return usuarioController;
    }

    public ClienteController getClienteController() {
        return clienteController;
    }

    public SucursalController getSucursalController() {
        return sucursalController;
    }

    public RutaController getRutaController() {
        return rutaController;
    }

    public TarifaController getTarifaController() {
        return tarifaController;
    }

    public EnvioController getEnvioController() {
        return envioController;
    }

    public SeguimientoController getSeguimientoController() {
        return seguimientoController;
    }

    public DespachoController getDespachoController() {
        return despachoController;
    }
}
