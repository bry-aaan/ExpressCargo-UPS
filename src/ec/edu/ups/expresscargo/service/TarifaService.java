package ec.edu.ups.expresscargo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ec.edu.ups.expresscargo.exception.BusinessRuleException;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.exception.ValidationException;
import ec.edu.ups.expresscargo.model.CalculoTarifa;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

/**
 * Lógica de negocio de tarifas y cálculo centralizado de costos de envío.
 * Fórmula única: costoTotal = tarifaBase + (pesoKg * precioPorKg).
 */
public class TarifaService {

    private final GenericRepository<Tarifa, String> tarifaRepository;
    private final RutaService rutaService;
    private final AuthService authService;

    public TarifaService(GenericRepository<Tarifa, String> tarifaRepository,
            RutaService rutaService,
            AuthService authService) {
        this.tarifaRepository = tarifaRepository;
        this.rutaService = rutaService;
        this.authService = authService;
    }

    public List<Tarifa> listarTodas() throws ExpressCargoException {
        authService.requireAuthenticated();
        return tarifaRepository.findAll();
    }

    public List<Tarifa> listarActivas() throws ExpressCargoException {
        authService.requireAuthenticated();
        return tarifaRepository.findBy(Tarifa::isActivo);
    }

    public Optional<Tarifa> buscarPorCodigo(String codigo) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return tarifaRepository.findById(codigo.trim().toUpperCase());
    }

    public Optional<Tarifa> buscarActivaPorRuta(String codigoRuta) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (codigoRuta == null || codigoRuta.trim().isEmpty()) {
            return Optional.empty();
        }
        String code = codigoRuta.trim().toUpperCase();
        List<Tarifa> matches = tarifaRepository.findBy(t ->
                t.isActivo() && code.equalsIgnoreCase(t.getCodigoRuta()));
        return matches.isEmpty() ? Optional.empty() : Optional.of(matches.get(0));
    }

    public void registrar(Tarifa tarifa) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarTarifa(tarifa);

        if (tarifaRepository.existsById(tarifa.getCodigo())) {
            throw new BusinessRuleException("Ya existe una tarifa con el código: " + tarifa.getCodigo());
        }
        if (tarifa.isActivo()) {
            verificarDuplicadoRutaActiva(tarifa.getCodigoRuta(), null);
        }
        if (tarifa.getFechaCreacion() == null) {
            tarifa.setFechaCreacion(LocalDateTime.now());
        }
        tarifaRepository.save(tarifa);
    }

    public void actualizar(Tarifa tarifa) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        validarTarifa(tarifa);

        Optional<Tarifa> existente = tarifaRepository.findById(tarifa.getCodigo());
        if (!existente.isPresent()) {
            throw new BusinessRuleException("No existe la tarifa con código: " + tarifa.getCodigo());
        }
        if (tarifa.isActivo()) {
            verificarDuplicadoRutaActiva(tarifa.getCodigoRuta(), tarifa.getCodigo());
        }
        tarifa.setFechaCreacion(existente.get().getFechaCreacion());
        tarifaRepository.update(tarifa);
    }

    public void eliminar(String codigo) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR);
        String cleanCode = ValidationUtil.validateCodigo(codigo, "Código de tarifa");
        if (!tarifaRepository.deleteById(cleanCode)) {
            throw new BusinessRuleException("No se encontró la tarifa con código: " + cleanCode);
        }
    }

    public BigDecimal calcularCosto(BigDecimal tarifaBase, BigDecimal precioPorKg, double pesoKg)
            throws ValidationException {
        ValidationUtil.validatePositiveWeight(pesoKg);
        if (tarifaBase == null || tarifaBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("La tarifa base debe ser un valor mayor o igual a cero.");
        }
        if (precioPorKg == null || precioPorKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El precio por kilogramo debe ser mayor que cero.");
        }
        BigDecimal pesoBd = BigDecimal.valueOf(pesoKg);
        BigDecimal costoPeso = precioPorKg.multiply(pesoBd);
        return tarifaBase.add(costoPeso).setScale(2, RoundingMode.HALF_UP);
    }

    public CalculoTarifa calcularParaSucursales(String codigoSucursalOrigen, String codigoSucursalDestino,
            double pesoKg) throws ExpressCargoException {
        authService.requireAuthenticated();
        ValidationUtil.validatePositiveWeight(pesoKg);

        if (codigoSucursalOrigen == null || codigoSucursalDestino == null) {
            throw new ValidationException("Debe seleccionar la sucursal de origen y la sucursal de destino.");
        }
        if (codigoSucursalOrigen.equalsIgnoreCase(codigoSucursalDestino)) {
            throw new ValidationException("La sucursal de origen y destino no pueden ser la misma.");
        }

        Ruta ruta = rutaService.buscarActivaPorSucursales(codigoSucursalOrigen, codigoSucursalDestino)
                .orElseThrow(() -> new BusinessRuleException(
                        "No existe una ruta activa configurada entre " + codigoSucursalOrigen
                                + " y " + codigoSucursalDestino + "."));

        return construirCalculo(ruta, pesoKg);
    }

    public CalculoTarifa calcularParaCodigoRuta(String codigoRuta, double pesoKg) throws ExpressCargoException {
        authService.requireAuthenticated();
        ValidationUtil.validatePositiveWeight(pesoKg);

        Ruta ruta = rutaService.buscarPorCodigo(codigoRuta)
                .orElseThrow(() -> new BusinessRuleException("La ruta indicada no existe: " + codigoRuta));

        return construirCalculo(ruta, pesoKg);
    }

    private CalculoTarifa construirCalculo(Ruta ruta, double pesoKg) throws ExpressCargoException {
        Tarifa tarifa = buscarActivaPorRuta(ruta.getCodigo())
                .orElseThrow(() -> new BusinessRuleException(
                        "La ruta " + ruta.getCodigo() + " no tiene una tarifa activa asignada."));

        BigDecimal tarifaBase = tarifa.getTarifaBase().setScale(2, RoundingMode.HALF_UP);
        BigDecimal precioPorKg = tarifa.getPrecioPorKg().setScale(2, RoundingMode.HALF_UP);
        BigDecimal costoPorPeso = precioPorKg.multiply(BigDecimal.valueOf(pesoKg)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = calcularCosto(tarifaBase, precioPorKg, pesoKg);

        return new CalculoTarifa(ruta, tarifa, pesoKg, tarifaBase, precioPorKg, costoPorPeso, total);
    }

    private void validarTarifa(Tarifa t) throws ExpressCargoException {
        if (t == null) {
            throw new ValidationException("Los datos de la tarifa son obligatorios.");
        }
        t.setCodigo(ValidationUtil.validateCodigo(t.getCodigo(), "Código de tarifa"));
        String codigoRuta = ValidationUtil.requireNotBlank(t.getCodigoRuta(), "Ruta").toUpperCase();
        t.setCodigoRuta(codigoRuta);

        if (!rutaService.buscarPorCodigo(codigoRuta).isPresent()) {
            throw new BusinessRuleException("La ruta seleccionada no existe: " + codigoRuta);
        }
        if (t.getTarifaBase() == null || t.getTarifaBase().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("La tarifa base debe ser mayor o igual a cero.");
        }
        if (t.getPrecioPorKg() == null || t.getPrecioPorKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El precio por kilogramo debe ser mayor que cero.");
        }
        t.setTarifaBase(t.getTarifaBase().setScale(2, RoundingMode.HALF_UP));
        t.setPrecioPorKg(t.getPrecioPorKg().setScale(2, RoundingMode.HALF_UP));
        t.setDescripcion(ValidationUtil.requireNotBlank(t.getDescripcion(), "Descripción"));
    }

    private void verificarDuplicadoRutaActiva(String codigoRuta, String codigoExcluido) throws ExpressCargoException {
        List<Tarifa> existentes = tarifaRepository.findBy(t ->
                t.isActivo()
                        && codigoRuta.equalsIgnoreCase(t.getCodigoRuta())
                        && (codigoExcluido == null || !codigoExcluido.equalsIgnoreCase(t.getCodigo())));
        if (!existentes.isEmpty()) {
            throw new BusinessRuleException(
                    "Ya existe una tarifa activa para la ruta " + codigoRuta
                            + " (" + existentes.get(0).getCodigo() + ").");
        }
    }
}
