package ec.edu.ups.expresscargo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ec.edu.ups.expresscargo.exception.BusinessRuleException;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.exception.ValidationException;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class ClienteService {

    private final GenericRepository<Cliente, String> clienteRepository;
    private final GenericRepository<Envio, String> envioRepository;
    private final AuthService authService;

    public ClienteService(GenericRepository<Cliente, String> clienteRepository,
            GenericRepository<Envio, String> envioRepository,
            AuthService authService) {
        this.clienteRepository = clienteRepository;
        this.envioRepository = envioRepository;
        this.authService = authService;
    }

    public List<Cliente> listarTodos() throws ExpressCargoException {
        authService.requireAuthenticated();
        return clienteRepository.findAll();
    }

    public List<Cliente> listarActivos() throws ExpressCargoException {
        authService.requireAuthenticated();
        return clienteRepository.findBy(Cliente::isActivo);
    }

    public List<Cliente> buscar(String criterio) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (criterio == null || criterio.trim().isEmpty()) {
            return clienteRepository.findAll();
        }
        String term = criterio.trim().toLowerCase();
        return clienteRepository.findBy(c ->
                c.getIdentificacion().toLowerCase().contains(term)
                        || c.getNombreCompleto().toLowerCase().contains(term)
                        || c.getCiudad().toLowerCase().contains(term)
                        || c.getCorreo().toLowerCase().contains(term));
    }

    public Optional<Cliente> buscarPorIdentificacion(String identificacion) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (identificacion == null || identificacion.trim().isEmpty()) {
            return Optional.empty();
        }
        return clienteRepository.findById(identificacion.trim());
    }

    public void registrar(Cliente cliente) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR, Rol.VENTANILLA);
        validarCliente(cliente);

        if (clienteRepository.existsById(cliente.getIdentificacion())) {
            throw new BusinessRuleException(
                    "Ya existe un cliente registrado con la identificación: " + cliente.getIdentificacion());
        }
        if (cliente.getFechaCreacion() == null) {
            cliente.setFechaCreacion(LocalDateTime.now());
        }
        clienteRepository.save(cliente);
    }

    public void actualizar(Cliente cliente) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR, Rol.VENTANILLA);
        validarCliente(cliente);

        Optional<Cliente> existente = clienteRepository.findById(cliente.getIdentificacion());
        if (!existente.isPresent()) {
            throw new BusinessRuleException(
                    "No existe un cliente con la identificación: " + cliente.getIdentificacion());
        }
        cliente.setFechaCreacion(existente.get().getFechaCreacion());
        clienteRepository.update(cliente);
    }

    public void eliminar(String identificacion) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        String cleanId = ValidationUtil.requireNotBlank(identificacion, "Identificación");

        List<Envio> asociados = envioRepository.findBy(e ->
                cleanId.equals(e.getCedulaRemitente()) || cleanId.equals(e.getCedulaDestinatario()));
        if (!asociados.isEmpty()) {
            throw new BusinessRuleException(
                    "No se puede eliminar el cliente porque tiene " + asociados.size()
                            + " envío(s) asociado(s). Puede marcarlo como inactivo en su lugar.");
        }
        if (!clienteRepository.deleteById(cleanId)) {
            throw new BusinessRuleException("No se encontró el cliente con identificación: " + cleanId);
        }
    }

    private void validarCliente(Cliente c) throws ValidationException {
        if (c == null) {
            throw new ValidationException("Los datos del cliente son obligatorios.");
        }
        c.setIdentificacion(ValidationUtil.validateIdentificacion(c.getIdentificacion()));
        c.setNombres(ValidationUtil.requireNotBlank(c.getNombres(), "Nombres"));
        c.setApellidos(ValidationUtil.requireNotBlank(c.getApellidos(), "Apellidos"));
        c.setTelefono(ValidationUtil.validateTelefono(c.getTelefono()));
        c.setDireccion(ValidationUtil.requireNotBlank(c.getDireccion(), "Dirección"));
        c.setCiudad(ValidationUtil.requireNotBlank(c.getCiudad(), "Ciudad"));
        c.setCorreo(ValidationUtil.validateEmail(c.getCorreo()));
    }
}
