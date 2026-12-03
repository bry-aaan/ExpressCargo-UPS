package ec.edu.ups.expresscargo.exception;

/**
 * Error producido cuando se infringe una regla de negocio del sistema.
 */
public class BusinessRuleException extends ExpressCargoException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
