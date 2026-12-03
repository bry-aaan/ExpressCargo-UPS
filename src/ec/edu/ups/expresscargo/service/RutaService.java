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
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class RutaService {

    private final GenericRepository<Ruta, String> rutaRepository;
    private final GenericRepository<Sucursal, String> sucursalRepository;
    private final GenericRepository<Tarifa, String> tarifaRepository;
    private final AuthService authService;

    public RutaService(GenericRepository<Ruta, String> rutaRepository,
            GenericRepository<Sucursal, String> sucursalRepository,
            GenericRepository<Tarifa, String> tarifaRepository,
            AuthService authService) {
        this.rutaRepository = rutaRepository;
        this.sucursalRepository = sucursalRepository;
        this.tarifaRepository = tarifaRepository;
        this.authService = authService;
    }

    public List<Ruta> listarTodas() throws ExpressCargoException {
        authService.requireAuthenticated();
        return rutaRepository.findAll();
    }

    public List<Ruta> listarActivas() throws ExpressCargoException {
        authService.requireAuthenticated();
        return rutaRepository.findBy(Ruta::isActivo);
    }

    public Optional<Ruta> buscarPorCodigo(String codigo) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return rutaRepository.findById(codigo.trim().toUpperCase());
    }

    public Optional<Ruta> buscarActivaPorSucursales(String codigoOrigen, String codigoDestino)
            throws ExpressCargoException {
        authService.requireAuthenticated();
        if (codigoOrigen == null || codigoDestino == null) {
            return Optional.empty();
        }
        String origen = codigoOrigen.trim().toUpperCase();
        String destino = codigoDestino.trim().toUpperCase();
        List<Ruta> matches = rutaRepository.findBy(r ->
                r.isActivo()
                        && origen.equalsIgnoreCase(r.getCodigoSucursalOrigen())
                        && destino.equalsIgnoreCase(r.getCodigoSucursalDestino()));
        return matches.isEmpty() ? Optional.empty() : Optional.of(matches.get(0));
    }

    public void registrar(Ruta ruta) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarRuta(ruta);

        if (rutaRepository.existsById(ruta.getCodigo())) {
            throw new BusinessRuleException("Ya existe una ruta registrada con el código: " + ruta.getCodigo());
        }
        verificarDuplicadoTrayecto(ruta.getCodigoSucursalOrigen(), ruta.getCodigoSucursalDestino(), null);

        if (ruta.getFechaCreacion() == null) {
            ruta.setFechaCreacion(LocalDateTime.now());
        }
        rutaRepository.save(ruta);
    }

    public void actualizar(Ruta ruta) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarRuta(ruta);

        Optional<Ruta> existente = rutaRepository.findById(ruta.getCodigo());
        if (!existente.isPresent()) {
            throw new BusinessRuleException("No existe la ruta con código: " + ruta.getCodigo());
        }
        if (ruta.isActivo()) {
            verificarDuplicadoTrayecto(ruta.getCodigoSucursalOrigen(), ruta.getCodigoSucursalDestino(), ruta.getCodigo());
        }
        ruta.setFechaCreacion(existente.get().getFechaCreacion());
        rutaRepository.update(ruta);
    }

    public void eliminar(String codigo) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        String cleanCode = ValidationUtil.validateCodigo(codigo, "Código de ruta");

        List<Tarifa> tarifas = tarifaRepository.findBy(t -> cleanCode.equalsIgnoreCase(t.getCodigoRuta()));
        if (!tarifas.isEmpty()) {
            throw new BusinessRuleException(
                    "No se puede eliminar la ruta porque tiene " + tarifas.size()
                            + " tarifa(s) configurada(s). Elimine primero sus tarifas o desactive la ruta.");
        }
        if (!rutaRepository.deleteById(cleanCode)) {
            throw new BusinessRuleException("No se encontró la ruta con código: " + cleanCode);
        }
    }

    private void validarRuta(Ruta r) throws ExpressCargoException {
        if (r == null) {
            throw new ValidationException("Los datos de la ruta son obligatorios.");
        }
        r.setCodigo(ValidationUtil.validateCodigo(r.getCodigo(), "Código de ruta"));
        String origen = ValidationUtil.requireNotBlank(r.getCodigoSucursalOrigen(), "Sucursal origen").toUpperCase();
        String destino = ValidationUtil.requireNotBlank(r.getCodigoSucursalDestino(), "Sucursal destino").toUpperCase();
        r.setCodigoSucursalOrigen(origen);
        r.setCodigoSucursalDestino(destino);

        if (origen.equalsIgnoreCase(destino)) {
            throw new ValidationException("La sucursal de origen y la sucursal de destino deben ser diferentes.");
        }
        if (!sucursalRepository.existsById(origen)) {
            throw new BusinessRuleException("La sucursal de origen no existe: " + origen);
        }
        if (!sucursalRepository.existsById(destino)) {
            throw new BusinessRuleException("La sucursal de destino no existe: " + destino);
        }
        if (r.getDistanciaKm() <= 0) {
            throw new ValidationException("La distancia en kilómetros debe ser mayor que cero.");
        }
        if (r.getTiempoEstimadoHoras() <= 0) {
            throw new ValidationException("El tiempo estimado en horas debe ser mayor que cero.");
        }
    }

    private void verificarDuplicadoTrayecto(String origen, String destino, String codigoExcluido)
            throws ExpressCargoException {
        List<Ruta> existentes = rutaRepository.findBy(r ->
                r.isActivo()
                        && origen.equalsIgnoreCase(r.getCodigoSucursalOrigen())
                        && destino.equalsIgnoreCase(r.getCodigoSucursalDestino())
                        && (codigoExcluido == null || !codigoExcluido.equalsIgnoreCase(r.getCodigo())));
        if (!existentes.isEmpty()) {
            throw new BusinessRuleException(
                    "Ya existe una ruta activa para el trayecto " + origen + " -> " + destino
                            + " (" + existentes.get(0).getCodigo() + ").");
        }
    }
}
