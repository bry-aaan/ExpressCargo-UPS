package ec.edu.ups.expresscargo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ec.edu.ups.expresscargo.exception.BusinessRuleException;
import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.CalculoTarifa;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.model.MovimientoEnvio;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.repository.SequenceRepository;
import ec.edu.ups.expresscargo.util.ValidationUtil;

public class EnvioService {

    private final GenericRepository<Envio, String> envioRepository;
    private final SequenceRepository sequenceRepository;
    private final ClienteService clienteService;
    private final SucursalService sucursalService;
    private final TarifaService tarifaService;
    private final AuthService authService;

    public EnvioService(GenericRepository<Envio, String> envioRepository,
            SequenceRepository sequenceRepository,
            ClienteService clienteService,
            SucursalService sucursalService,
            TarifaService tarifaService,
            AuthService authService) {
        this.envioRepository = envioRepository;
        this.sequenceRepository = sequenceRepository;
        this.clienteService = clienteService;
        this.sucursalService = sucursalService;
        this.tarifaService = tarifaService;
        this.authService = authService;
    }

    public List<Envio> listarTodos() throws ExpressCargoException {
        authService.requireAuthenticated();
        List<Envio> list = envioRepository.findAll();
        list.sort(Comparator.comparing(Envio::getFechaRegistro).reversed());
        return list;
    }

    public List<Envio> listarPendientes() throws ExpressCargoException {
        authService.requireAuthenticated();
        return listarTodos().stream()
                .filter(e -> !e.getEstadoActual().esFinal())
                .collect(Collectors.toList());
    }

    public List<Envio> listarPorEstado(EstadoEnvio estado) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (estado == null) {
            return listarTodos();
        }
        return listarTodos().stream()
                .filter(e -> e.getEstadoActual() == estado)
                .collect(Collectors.toList());
    }

    public Optional<Envio> buscarPorGuia(String numeroGuia) throws ExpressCargoException {
        authService.requireAuthenticated();
        if (numeroGuia == null || numeroGuia.trim().isEmpty()) {
            return Optional.empty();
        }
        return envioRepository.findById(numeroGuia.trim().toUpperCase());
    }

    public CalculoTarifa calcularTarifaEnvio(String codigoSucursalOrigen, String codigoSucursalDestino,
            double pesoKg) throws ExpressCargoException {
        return tarifaService.calcularParaSucursales(codigoSucursalOrigen, codigoSucursalDestino, pesoKg);
    }

    public Envio registrarEnvio(String cedulaRemitente, String cedulaDestinatario,
            String codigoSucursalOrigen, String codigoSucursalDestino,
            String descripcionPaquete, double pesoKg) throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR, Rol.VENTANILLA);

        String remId = ValidationUtil.requireNotBlank(cedulaRemitente, "Remitente");
        String destId = ValidationUtil.requireNotBlank(cedulaDestinatario, "Destinatario");
        String origenCode = ValidationUtil.requireNotBlank(codigoSucursalOrigen, "Sucursal origen").toUpperCase();
        String destinoCode = ValidationUtil.requireNotBlank(codigoSucursalDestino, "Sucursal destino").toUpperCase();
        String descripcion = ValidationUtil.requireNotBlank(descripcionPaquete, "Descripción del paquete");
        ValidationUtil.validatePositiveWeight(pesoKg);

        Cliente remitente = clienteService.buscarPorIdentificacion(remId)
                .orElseThrow(() -> new BusinessRuleException("El cliente remitente no existe: " + remId));
        if (!remitente.isActivo()) {
            throw new BusinessRuleException("El cliente remitente se encuentra inactivo.");
        }

        Cliente destinatario = clienteService.buscarPorIdentificacion(destId)
                .orElseThrow(() -> new BusinessRuleException("El cliente destinatario no existe: " + destId));
        if (!destinatario.isActivo()) {
            throw new BusinessRuleException("El cliente destinatario se encuentra inactivo.");
        }

        Sucursal origen = sucursalService.buscarPorCodigo(origenCode)
                .orElseThrow(() -> new BusinessRuleException("La sucursal de origen no existe: " + origenCode));
        if (!origen.isActivo()) {
            throw new BusinessRuleException("La sucursal de origen se encuentra inactiva.");
        }

        Sucursal destino = sucursalService.buscarPorCodigo(destinoCode)
                .orElseThrow(() -> new BusinessRuleException("La sucursal de destino no existe: " + destinoCode));
        if (!destino.isActivo()) {
            throw new BusinessRuleException("La sucursal de destino se encuentra inactiva.");
        }

        CalculoTarifa calculo = tarifaService.calcularParaSucursales(origenCode, destinoCode, pesoKg);
        String numeroGuia = generarNumeroGuiaUnico();
        LocalDateTime ahora = LocalDateTime.now();
        Usuario usuario = authService.getUsuarioActual();
        String responsable = usuario != null ? usuario.getUsername() : "sistema";

        Envio envio = new Envio(
                numeroGuia,
                remitente.getIdentificacion(),
                destinatario.getIdentificacion(),
                origen.getCodigo(),
                destino.getCodigo(),
                calculo.getRuta().getCodigo(),
                descripcion,
                pesoKg,
                calculo.getTarifaBase(),
                calculo.getPrecioPorKg(),
                calculo.getCostoTotal(),
                EstadoEnvio.RECIBIDO,
                ahora,
                responsable,
                null);

        envio.agregarMovimiento(new MovimientoEnvio(
                ahora,
                EstadoEnvio.RECIBIDO,
                responsable,
                "Paquete recibido y guía emitida en " + origen.getNombre() + " (" + origen.getCiudad() + ")."));

        envioRepository.save(envio);
        return envio;
    }

    public Envio actualizarEstado(String numeroGuia, EstadoEnvio nuevoEstado, String observacion)
            throws ExpressCargoException {
        authService.requireRole(Rol.ADMINISTRADOR, Rol.DESPACHO);

        String guiaClean = ValidationUtil.requireNotBlank(numeroGuia, "Número de guía").toUpperCase();
        if (nuevoEstado == null) {
            throw new BusinessRuleException("Debe indicar el nuevo estado del envío.");
        }

        Envio envio = envioRepository.findById(guiaClean)
                .orElseThrow(() -> new BusinessRuleException("No existe un envío registrado con la guía: " + guiaClean));

        EstadoEnvio estadoActual = envio.getEstadoActual();
        if (estadoActual.esFinal()) {
            throw new BusinessRuleException(
                    "El envío " + guiaClean + " ya se encuentra en estado ENTREGADO y no puede modificarse.");
        }

        if (!estadoActual.puedeTransicionarA(nuevoEstado)) {
            EstadoEnvio esperado = estadoActual.siguiente();
            throw new BusinessRuleException(
                    "Transición de estado no permitida: el paquete está en '" + estadoActual.getEtiqueta()
                            + "' y solo puede avanzar al estado '" + esperado.getEtiqueta() + "'.");
        }

        String detalle = (observacion != null && !observacion.trim().isEmpty())
                ? observacion.trim()
                : generarObservacionPorDefecto(nuevoEstado, envio);

        Usuario responsable = authService.getUsuarioActual();
        envio.setEstadoActual(nuevoEstado);
        envio.agregarMovimiento(new MovimientoEnvio(
                LocalDateTime.now(),
                nuevoEstado,
                responsable.getUsername(),
                detalle));

        envioRepository.update(envio);
        return envio;
    }

    public int contarTotal() throws ExpressCargoException {
        return listarTodos().size();
    }

    public int contarPendientes() throws ExpressCargoException {
        return (int) listarTodos().stream().filter(e -> !e.getEstadoActual().esFinal()).count();
    }

    public int contarEntregados() throws ExpressCargoException {
        return (int) listarTodos().stream().filter(e -> e.getEstadoActual().esFinal()).count();
    }

    public int contarPorEstado(EstadoEnvio estado) throws ExpressCargoException {
        return (int) listarTodos().stream().filter(e -> e.getEstadoActual() == estado).count();
    }

    private synchronized String generarNumeroGuiaUnico() throws ExpressCargoException {
        int year = LocalDate.now().getYear();
        String guia;
        do {
            long seq = sequenceRepository.nextValue();
            guia = String.format("EXC-%d-%06d", year, seq);
        } while (envioRepository.existsById(guia));
        return guia;
    }

    private String generarObservacionPorDefecto(EstadoEnvio estado, Envio envio) {
        switch (estado) {
            case EN_TRANSITO:
                return "Encomienda despachada en ruta " + envio.getCodigoRuta() + ".";
            case EN_DESTINO:
                return "Encomienda arribó a sucursal de destino " + envio.getCodigoSucursalDestino() + ".";
            case ENTREGADO:
                return "Encomienda entregada satisfactoriamente al destinatario.";
            default:
                return "Movimiento registrado.";
        }
    }
}
