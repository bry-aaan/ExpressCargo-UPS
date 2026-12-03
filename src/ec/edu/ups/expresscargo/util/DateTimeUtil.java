package ec.edu.ups.expresscargo.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Formateo y conversión uniforme de fechas y horas.
 */
public final class DateTimeUtil {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DateTimeUtil() {
    }

    public static String formatIso(LocalDateTime dateTime) {
        if (dateTime == null) {
            return ISO_FORMATTER.format(LocalDateTime.now());
        }
        return ISO_FORMATTER.format(dateTime);
    }

    public static LocalDateTime parseIso(String text) {
        if (text == null || text.trim().isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(text.trim(), ISO_FORMATTER);
        } catch (DateTimeParseException ex) {
            return LocalDateTime.now();
        }
    }

    public static String formatDisplay(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return DISPLAY_FORMATTER.format(dateTime);
    }

    public static String formatDateOnly(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return DATE_ONLY_FORMATTER.format(dateTime);
    }
}
