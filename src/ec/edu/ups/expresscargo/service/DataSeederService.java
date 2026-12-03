package ec.edu.ups.expresscargo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.model.MovimientoEnvio;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.repository.GenericRepository;
import ec.edu.ups.expresscargo.repository.SequenceRepository;

public class DataSeederService {

    public static final String DEMO_ADMIN_USER = "admin";
    public static final String DEMO_ADMIN_PASS = "admin123";

    public static final String DEMO_VENTANILLA_USER = "ventanilla";
    public static final String DEMO_VENTANILLA_PASS = "vent123";

    public static final String DEMO_DESPACHO_USER = "despacho";
    public static final String DEMO_DESPACHO_PASS = "desp123";

    private final GenericRepository<Usuario, String> usuarioRepository;
    private final GenericRepository<Cliente, String> clienteRepository;
    private final GenericRepository<Sucursal, String> sucursalRepository;
    private final GenericRepository<Ruta, String> rutaRepository;
    private final GenericRepository<Tarifa, String> tarifaRepository;
    private final GenericRepository<Envio, String> envioRepository;
    private final SequenceRepository sequenceRepository;

    public DataSeederService(
            GenericRepository<Usuario, String> usuarioRepository,
            GenericRepository<Cliente, String> clienteRepository,
            GenericRepository<Sucursal, String> sucursalRepository,
            GenericRepository<Ruta, String> rutaRepository,
            GenericRepository<Tarifa, String> tarifaRepository,
            GenericRepository<Envio, String> envioRepository,
            SequenceRepository sequenceRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.sucursalRepository = sucursalRepository;
        this.rutaRepository = rutaRepository;
        this.tarifaRepository = tarifaRepository;
        this.envioRepository = envioRepository;
        this.sequenceRepository = sequenceRepository;
    }

    public void seedIfEmpty() throws PersistenceException {
        seedUsuarios();
        seedSucursales();
        seedRutas();
        seedTarifas();
        seedClientes();
        seedEnvios();
        sincronizarSecuencia();
    }

    private void seedUsuarios() throws PersistenceException {
        if (!usuarioRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime base = LocalDateTime.of(2026, 11, 1, 8, 0);
        usuarioRepository.save(new Usuario(
                DEMO_ADMIN_USER, DEMO_ADMIN_PASS, Rol.ADMINISTRADOR,
                "1710011223", "Carlos Andrés", "Mendoza Ríos",
                "0991122334", "admin@expresscargo.ec", base, true));
        usuarioRepository.save(new Usuario(
                DEMO_VENTANILLA_USER, DEMO_VENTANILLA_PASS, Rol.VENTANILLA,
                "1722334455", "María Fernanda", "López Cevallos",
                "0982233445", "ventanilla@expresscargo.ec", base, true));
        usuarioRepository.save(new Usuario(
                DEMO_DESPACHO_USER, DEMO_DESPACHO_PASS, Rol.DESPACHO,
                "1733445566", "Jorge Eduardo", "Paredes Quiñónez",
                "0973344556", "despacho@expresscargo.ec", base, true));
    }

    private void seedSucursales() throws PersistenceException {
        if (!sucursalRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime base = LocalDateTime.of(2026, 11, 1, 8, 30);
        sucursalRepository.save(new Sucursal(
                "SUC-UIO", "Matriz Quito Norte", "Quito",
                "Av. 10 de Agosto N34-120 y Naciones Unidas", "022456789", base, true));
        sucursalRepository.save(new Sucursal(
                "SUC-GYE", "Agencia Guayaquil Centro", "Guayaquil",
                "Av. 9 de Octubre 415 y Boyacá", "042345678", base, true));
        sucursalRepository.save(new Sucursal(
                "SUC-CUE", "Agencia Cuenca Sur", "Cuenca",
                "Av. Remigio Crespo 2-45 y Agustín Cueva", "072812345", base, true));
        sucursalRepository.save(new Sucursal(
                "SUC-AMB", "Agencia Ambato Terminal", "Ambato",
                "Av. Cevallos 12-30 y Montalvo", "032421234", base, true));
    }

    private void seedRutas() throws PersistenceException {
        if (!rutaRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime base = LocalDateTime.of(2026, 11, 1, 9, 0);
        rutaRepository.save(new Ruta("RUT-UIO-GYE", "SUC-UIO", "SUC-GYE", 420.0, 8, base, true));
        rutaRepository.save(new Ruta("RUT-GYE-UIO", "SUC-GYE", "SUC-UIO", 420.0, 8, base, true));
        rutaRepository.save(new Ruta("RUT-UIO-CUE", "SUC-UIO", "SUC-CUE", 450.0, 9, base, true));
        rutaRepository.save(new Ruta("RUT-CUE-UIO", "SUC-CUE", "SUC-UIO", 450.0, 9, base, true));
        rutaRepository.save(new Ruta("RUT-UIO-AMB", "SUC-UIO", "SUC-AMB", 150.0, 3, base, true));
        rutaRepository.save(new Ruta("RUT-GYE-CUE", "SUC-GYE", "SUC-CUE", 195.0, 4, base, true));
    }

    private void seedTarifas() throws PersistenceException {
        if (!tarifaRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime base = LocalDateTime.of(2026, 11, 1, 9, 15);
        tarifaRepository.save(new Tarifa("TAR-001", "RUT-UIO-GYE",
                new BigDecimal("4.50"), new BigDecimal("1.25"), "Tarifa demo estándar Quito - Guayaquil", base, true));
        tarifaRepository.save(new Tarifa("TAR-002", "RUT-GYE-UIO",
                new BigDecimal("4.50"), new BigDecimal("1.25"), "Tarifa demo estándar Guayaquil - Quito", base, true));
        tarifaRepository.save(new Tarifa("TAR-003", "RUT-UIO-CUE",
                new BigDecimal("5.00"), new BigDecimal("1.35"), "Tarifa demo estándar Quito - Cuenca", base, true));
        tarifaRepository.save(new Tarifa("TAR-004", "RUT-CUE-UIO",
                new BigDecimal("5.00"), new BigDecimal("1.35"), "Tarifa demo estándar Cuenca - Quito", base, true));
        tarifaRepository.save(new Tarifa("TAR-005", "RUT-UIO-AMB",
                new BigDecimal("3.00"), new BigDecimal("0.85"), "Tarifa demo corta distancia Quito - Ambato", base, true));
        tarifaRepository.save(new Tarifa("TAR-006", "RUT-GYE-CUE",
                new BigDecimal("3.75"), new BigDecimal("1.05"), "Tarifa demo regional Guayaquil - Cuenca", base, true));
    }

    private void seedClientes() throws PersistenceException {
        if (!clienteRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime base = LocalDateTime.of(2026, 11, 2, 10, 0);
        clienteRepository.save(new Cliente(
                "1712345678", "Ana Lucía", "Torres Villacís", "0994567890",
                "Av. Eloy Alfaro N40-210", "Quito", "ana.torres@correo.ec", base, true));
        clienteRepository.save(new Cliente(
                "0923456789", "Luis Eduardo", "Viteri Zambrano", "0985678901",
                "Cdla. Urdesa Central, Calle 4ta", "Guayaquil", "luis.viteri@correo.ec", base, true));
        clienteRepository.save(new Cliente(
                "0104567890", "Sofía Valeria", "Morales Ordóñez", "0976789012",
                "Calle Larga 7-18 y Luis Cordero", "Cuenca", "sofia.morales@correo.ec", base, true));
        clienteRepository.save(new Cliente(
                "1805678901", "Diego Alejandro", "Salazar Núñez", "0967890123",
                "Av. Miraflores y Las Dalias", "Ambato", "diego.salazar@correo.ec", base, true));
    }

    private void seedEnvios() throws PersistenceException {
        if (!envioRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime d1 = LocalDateTime.of(2026, 11, 20, 9, 15);
        Envio e1 = new Envio(
                "EXC-2026-000001", "1712345678", "0923456789",
                "SUC-UIO", "SUC-GYE", "RUT-UIO-GYE",
                "Caja con accesorios electrónicos", 3.5,
                new BigDecimal("4.50"), new BigDecimal("1.25"), new BigDecimal("8.88"),
                EstadoEnvio.ENTREGADO, d1, DEMO_VENTANILLA_USER,
                Arrays.asList(
                        new MovimientoEnvio(d1, EstadoEnvio.RECIBIDO, DEMO_VENTANILLA_USER,
                                "Paquete recibido y guía emitida en Matriz Quito Norte (Quito)."),
                        new MovimientoEnvio(d1.plusHours(4), EstadoEnvio.EN_TRANSITO, DEMO_DESPACHO_USER,
                                "Despachado en unidad de carga interprovincial #14."),
                        new MovimientoEnvio(d1.plusHours(13), EstadoEnvio.EN_DESTINO, DEMO_DESPACHO_USER,
                                "Paquete arribó a Agencia Guayaquil Centro."),
                        new MovimientoEnvio(d1.plusHours(18), EstadoEnvio.ENTREGADO, DEMO_DESPACHO_USER,
                                "Entregado con firma de recepción al destinatario.")));

        LocalDateTime d2 = LocalDateTime.of(2026, 11, 28, 11, 30);
        Envio e2 = new Envio(
                "EXC-2026-000002", "1712345678", "0104567890",
                "SUC-UIO", "SUC-CUE", "RUT-UIO-CUE",
                "Documentación comercial y catálogos", 2.0,
                new BigDecimal("5.00"), new BigDecimal("1.35"), new BigDecimal("7.70"),
                EstadoEnvio.EN_TRANSITO, d2, DEMO_VENTANILLA_USER,
                Arrays.asList(
                        new MovimientoEnvio(d2, EstadoEnvio.RECIBIDO, DEMO_VENTANILLA_USER,
                                "Paquete recibido y guía emitida en Matriz Quito Norte (Quito)."),
                        new MovimientoEnvio(d2.plusHours(5), EstadoEnvio.EN_TRANSITO, DEMO_DESPACHO_USER,
                                "En tránsito hacia Agencia Cuenca Sur.")));

        LocalDateTime d3 = LocalDateTime.of(2026, 12, 1, 14, 10);
        Envio e3 = new Envio(
                "EXC-2026-000003", "0923456789", "1805678901",
                "SUC-UIO", "SUC-AMB", "RUT-UIO-AMB",
                "Repuestos livianos embalados", 1.5,
                new BigDecimal("3.00"), new BigDecimal("0.85"), new BigDecimal("4.28"),
                EstadoEnvio.RECIBIDO, d3, DEMO_VENTANILLA_USER,
                Arrays.asList(
                        new MovimientoEnvio(d3, EstadoEnvio.RECIBIDO, DEMO_VENTANILLA_USER,
                                "Paquete recibido y guía emitida en Matriz Quito Norte (Quito).")));

        envioRepository.save(e1);
        envioRepository.save(e2);
        envioRepository.save(e3);
    }

    private void sincronizarSecuencia() throws PersistenceException {
        long maxSeq = 0L;
        for (Envio e : envioRepository.findAll()) {
            String guia = e.getNumeroGuia();
            if (guia != null && guia.contains("-")) {
                String[] parts = guia.split("-");
                try {
                    long parsed = Long.parseLong(parts[parts.length - 1]);
                    if (parsed > maxSeq) {
                        maxSeq = parsed;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignora formatos no numéricos en sufijo.
                }
            }
        }
        sequenceRepository.ensureAtLeast(maxSeq);
    }
}
