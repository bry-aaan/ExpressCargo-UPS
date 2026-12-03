package ec.edu.ups.expresscargo.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Utilidades de escape para persistencia segura en archivos delimitados.
 */
public final class CsvEscapeUtil {

    private CsvEscapeUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '|':
                    sb.append("\\p");
                    break;
                case '~':
                    sb.append("\\t");
                    break;
                case '^':
                    sb.append("\\c");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    public static String unescape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case '\\':
                        sb.append('\\');
                        break;
                    case 'p':
                        sb.append('|');
                        break;
                    case 't':
                        sb.append('~');
                        break;
                    case 'c':
                        sb.append('^');
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    default:
                        sb.append(next);
                        break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static List<String> split(String line, char delimiter) {
        List<String> parts = new ArrayList<>();
        if (line == null) {
            return parts;
        }
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == delimiter) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts;
    }
}
