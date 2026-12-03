package ec.edu.ups.expresscargo.exception;

/**
 * Error producido al leer o escribir información en archivos de persistencia.
 */
public class PersistenceException extends ExpressCargoException {

    private static final long serialVersionUID = 1L;

    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
