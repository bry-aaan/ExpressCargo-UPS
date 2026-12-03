package ec.edu.ups.expresscargo.model;

/**
 * Roles de acceso autorizados en ExpressCargo.
 */
public enum Rol {

    ADMINISTRADOR("Administrador", "Gestión integral de usuarios, clientes, sucursales, rutas, tarifas y envíos"),
    VENTANILLA("Ventanilla", "Registro de clientes, nuevos envíos, generación de guías y seguimiento"),
    DESPACHO("Despacho", "Consulta de envíos pendientes, actualización de estados y movimientos");

    private final String nombreMostrar;
    private final String descripcion;

    Rol(String nombreMostrar, String descripcion) {
        this.nombreMostrar = nombreMostrar;
        this.descripcion = descripcion;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static Rol fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("El rol no puede ser nulo.");
        }
        String normalized = value.trim().toUpperCase();
        for (Rol rol : values()) {
            if (rol.name().equals(normalized) || rol.nombreMostrar.toUpperCase().equals(normalized)) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol no reconocido: " + value);
    }

    @Override
    public String toString() {
        return nombreMostrar;
    }
}
