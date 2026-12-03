package ec.edu.ups.expresscargo.controller;

import java.time.LocalDateTime;
import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.service.ClienteService;

public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    public List<Cliente> listarClientes() throws ExpressCargoException {
        return clienteService.listarTodos();
    }

    public List<Cliente> buscarClientes(String criterio) throws ExpressCargoException {
        return clienteService.buscar(criterio);
    }

    public void registrarCliente(String identificacion, String nombres, String apellidos,
            String telefono, String direccion, String ciudad, String correo, boolean activo)
            throws ExpressCargoException {
        Cliente cliente = new Cliente(identificacion, nombres, apellidos, telefono,
                direccion, ciudad, correo, LocalDateTime.now(), activo);
        clienteService.registrar(cliente);
    }

    public void actualizarCliente(String identificacion, String nombres, String apellidos,
            String telefono, String direccion, String ciudad, String correo, boolean activo)
            throws ExpressCargoException {
        Cliente cliente = new Cliente(identificacion, nombres, apellidos, telefono,
                direccion, ciudad, correo, LocalDateTime.now(), activo);
        clienteService.actualizar(cliente);
    }

    public void eliminarCliente(String identificacion) throws ExpressCargoException {
        clienteService.eliminar(identificacion);
    }
}
