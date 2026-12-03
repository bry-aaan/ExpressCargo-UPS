package ec.edu.ups.expresscargo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ec.edu.ups.expresscargo.exception.BusinessRuleException;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.exception.ValidationException;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class SucursalService {

    private final GenericRepository<Sucursal, String> sucursalRepository;
    private final GenericRepository<Ruta, String> rutaRepository;
    private final AuthService authService;

    public SucursalService(GenericRepository<Sucursal, String> sucursalRepository,
            GenericRepository<Ruta, String> rutaRepository,
            AuthService authService) {
        this.sucursalRepository = sucursalRepository;
        this.rutaRepository = rutaRepository;
        this.authService = authService;
    }

    public List<Sucursal> listarTodas() throws ExpressCargoException {
        authService.requireAuthenticated();
        return sucursalRepository.findAll();
    }

    public List<Sucursal> listarActivas() throws ExpressCargoException {
        authService.requireAuthenticated();
        return sucursalRepository.findBy(Sucursal::isActivo);
    }

    public Optional<Sucursal> buscarPorCodigo(String codigo) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return sucursalRepository.findById(codigo.trim().toUpperCase());
    }

    public void registrar(Sucursal sucursal) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarSucursal(sucursal);

        if (sucursalRepository.existsById(sucursal.getCodigo())) {
            throw new BusinessRuleException("Ya existe una sucursal con el código: " + sucursal.getCodigo());
        }
        if (sucursal.getFechaCreacion() == null) {
            sucursal.setFechaCreacion(LocalDateTime.now());
        }
        sucursalRepository.save(sucursal);
    }

    public void actualizar(Sucursal sucursal) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarSucursal(sucursal);

        Optional<Sucursal> existente = sucursalRepository.findById(sucursal.getCodigo());
        if (!existente.isPresent()) {
            throw new BusinessRuleException("No existe una sucursal con el código: " + sucursal.getCodigo());
        }
        sucursal.setFechaCreacion(existente.get().getFechaCreacion());
        sucursalRepository.update(sucursal);
    }

    public void eliminar(String codigo) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        String cleanCode = ValidationUtil.validateCodigo(codigo, "Código de sucursal");

        List<Ruta> rutasAsociadas = rutaRepository.findBy(r ->
                cleanCode.equalsIgnoreCase(r.getCodigoSucursalOrigen())
                        || cleanCode.equalsIgnoreCase(r.getCodigoSucursalDestino()));
        if (!rutasAsociadas.isEmpty()) {
            throw new BusinessRuleException(
                    "No se puede eliminar la sucursal porque está vinculada a " + rutasAsociadas.size()
                            + " ruta(s). Puede desactivarla en su lugar.");
        }
        if (!sucursalRepository.deleteById(cleanCode)) {
            throw new BusinessRuleException("No se encontró la sucursal con código: " + cleanCode);
        }
    }

    private void validarSucursal(Sucursal s) throws ValidationException {
        if (s == null) {
            throw new ValidationException("Los datos de la sucursal son obligatorios.");
        }
        s.setCodigo(ValidationUtil.validateCodigo(s.getCodigo(), "Código"));
        s.setNombre(ValidationUtil.requireNotBlank(s.getNombre(), "Nombre de sucursal"));
        s.setCiudad(ValidationUtil.requireNotBlank(s.getCiudad(), "Ciudad"));
        s.setDireccion(ValidationUtil.requireNotBlank(s.getDireccion(), "Dirección"));
        s.setTelefono(ValidationUtil.validateTelefono(s.getTelefono()));
    }
}
