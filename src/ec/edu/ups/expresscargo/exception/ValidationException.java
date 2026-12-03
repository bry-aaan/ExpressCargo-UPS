package ec.edu.ups.expresscargo.exception;

/**
 * Error producido cuando los datos ingresados no cumplen las reglas de validación.
 */
public class ValidationException extends ExpressCargoException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
