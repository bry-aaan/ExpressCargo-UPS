package ec.edu.ups.expresscargo.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import ec.edu.ups.expresscargo.exception.ValidationException;

/**
 * Validaciones centralizadas de campos y formatos del sistema.
 */
public final class ValidationUtil {

    private static final Pattern IDENTIFICACION_PATTERN = Pattern.compile("^\\d{10}(\\d{3})?$");
    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^\\d{7,10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern CODIGO_PATTERN = Pattern.compile("^[A-Z0-9_-]{3,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,25}$");

    private ValidationUtil() {
    }

    public static String requireNotBlank(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("El campo '" + fieldName + "' es obligatorio.");
        }
        return value.trim();
    }

    public static String validateIdentificacion(String identificacion) throws ValidationException {
        String clean = requireNotBlank(identificacion, "Identificación");
        if (!IDENTIFICACION_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("La identificación debe tener 10 dígitos (cédula) o 13 dígitos (RUC).");
        }
        return clean;
    }

    public static String validateTelefono(String telefono) throws ValidationException {
        String clean = requireNotBlank(telefono, "Teléfono");
        if (!TELEFONO_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("El teléfono debe contener únicamente entre 7 y 10 dígitos numéricos.");
        }
        return clean;
    }

    public static String validateEmail(String email) throws ValidationException {
        String clean = requireNotBlank(email, "Correo electrónico");
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("Ingrese un correo electrónico válido (ejemplo: usuario@dominio.com).");
        }
        return clean.toLowerCase();
    }

    public static String validateCodigo(String codigo, String fieldName) throws ValidationException {
        String clean = requireNotBlank(codigo, fieldName).toUpperCase();
        if (!CODIGO_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("El campo '" + fieldName + "' debe tener entre 3 y 20 caracteres alfanuméricos, guiones o guiones bajos.");
        }
        return clean;
    }

    public static String validateUsername(String username) throws ValidationException {
        String clean = requireNotBlank(username, "Usuario").toLowerCase();
        if (!USERNAME_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("El usuario debe tener entre 3 y 25 caracteres (letras, números, punto, guion o guion bajo).");
        }
        return clean;
    }

    public static String validatePassword(String password) throws ValidationException {
        String clean = requireNotBlank(password, "Contraseña");
        if (clean.length() < 4) {
            throw new ValidationException("La contraseña debe tener al menos 4 caracteres.");
        }
        return clean;
    }

    public static double parsePositiveDouble(String rawValue, String fieldName) throws ValidationException {
        String clean = requireNotBlank(rawValue, fieldName).replace(",", ".");
        try {
            double val = Double.parseDouble(clean);
            if (Double.isNaN(val) || Double.isInfinite(val) || val <= 0) {
                throw new ValidationException("El campo '" + fieldName + "' debe ser un número mayor que cero.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new ValidationException("El campo '" + fieldName + "' debe contener un valor numérico válido.");
        }
    }

    public static int parsePositiveInt(String rawValue, String fieldName) throws ValidationException {
        String clean = requireNotBlank(rawValue, fieldName);
        try {
            int val = Integer.parseInt(clean);
            if (val <= 0) {
                throw new ValidationException("El campo '" + fieldName + "' debe ser un número entero mayor que cero.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new ValidationException("El campo '" + fieldName + "' debe contener un número entero válido.");
        }
    }

    public static BigDecimal parseNonNegativeBigDecimal(String rawValue, String fieldName) throws ValidationException {
        String clean = requireNotBlank(rawValue, fieldName).replace(",", ".");
        try {
            BigDecimal val = new BigDecimal(clean);
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException("El campo '" + fieldName + "' no puede ser negativo.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new ValidationException("El campo '" + fieldName + "' debe contener un monto numérico válido.");
        }
    }

    public static BigDecimal parsePositiveBigDecimal(String rawValue, String fieldName) throws ValidationException {
        BigDecimal val = parseNonNegativeBigDecimal(rawValue, fieldName);
        if (val.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El campo '" + fieldName + "' debe ser mayor que cero.");
        }
        return val;
    }

    public static void validatePositiveWeight(double pesoKg) throws ValidationException {
        if (Double.isNaN(pesoKg) || Double.isInfinite(pesoKg) || pesoKg <= 0) {
            throw new ValidationException("El peso del paquete debe ser mayor que cero kilogramos.");
        }
        if (pesoKg > 5000.0) {
            throw new ValidationException("El peso ingresado excede el límite máximo permitido por encomienda (5000 kg).");
        }
    }
}
