package ec.edu.ups.expresscargo.exception;

/**
 * Error producido cuando un usuario intenta ejecutar una acción fuera de su rol.
 */
public class AuthorizationException extends ExpressCargoException {

    private static final long serialVersionUID = 1L;

    public AuthorizationException(String message) {
        super(message);
    }
}
