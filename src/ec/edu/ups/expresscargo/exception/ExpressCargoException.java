package ec.edu.ups.expresscargo.exception;

/**
 * Excepción base del dominio de ExpressCargo.
 */
public class ExpressCargoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ExpressCargoException(String message) {
        super(message);
    }

    public ExpressCargoException(String message, Throwable cause) {
        super(message, cause);
    }
}
