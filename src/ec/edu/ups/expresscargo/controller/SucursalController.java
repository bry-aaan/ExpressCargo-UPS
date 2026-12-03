package ec.edu.ups.expresscargo.controller;

import java.time.LocalDateTime;
import java.util.List;

import ec.edu.ups.expresscargo.exception.ExpressCargoException;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.service.SucursalService;

public class SucursalController {

    private final SucursalService sucursalService;

    public SucursalController(SucursalService sucursalService) {
        this.sucursalService = sucursalService;
    }

    public List<Sucursal> listarSucursales() throws ExpressCargoException {
        return sucursalService.listarTodas();
    }

    public void registrarSucursal(String codigo, String nombre, String ciudad,
            String direccion, String telefono, boolean activo) throws ExpressCargoException {
        Sucursal s = new Sucursal(codigo, nombre, ciudad, direccion, telefono, LocalDateTime.now(), activo);
        sucursalService.registrar(s);
    }

    public void actualizarSucursal(String codigo, String nombre, String ciudad,
            String direccion, String telefono, boolean activo) throws ExpressCargoException {
        Sucursal s = new Sucursal(codigo, nombre, ciudad, direccion, telefono, LocalDateTime.now(), activo);
        sucursalService.actualizar(s);
    }

    public void eliminarSucursal(String codigo) throws ExpressCargoException {
        sucursalService.eliminar(codigo);
    }
}
