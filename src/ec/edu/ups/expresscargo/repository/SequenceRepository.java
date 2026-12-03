package ec.edu.ups.expresscargo.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import ec.edu.ups.expresscargo.exception.PersistenceException;

/**
 * Persiste una secuencia numérica incremental para garantizar guías únicas entre reinicios.
 */
public class SequenceRepository {

    private final Path filePath;

    public SequenceRepository(Path filePath) throws PersistenceException {
        this.filePath = filePath;
        ensureInitialized();
    }

    private void ensureInitialized() throws PersistenceException {
        try {
            Path parent = filePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                Files.write(filePath, "0".getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException ex) {
            throw new PersistenceException("No se pudo inicializar el archivo de secuencia de guías.", ex);
        }
    }

    public synchronized long currentValue() throws PersistenceException {
        ensureInitialized();
        try {
            String content = new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                return 0L;
            }
            return Long.parseLong(content);
        } catch (IOException | NumberFormatException ex) {
            throw new PersistenceException("Error al leer la secuencia de guías persistida.", ex);
        }
    }

    public synchronized long nextValue() throws PersistenceException {
        long next = currentValue() + 1L;
        writeValue(next);
        return next;
    }

    public synchronized void ensureAtLeast(long minimumValue) throws PersistenceException {
        long current = currentValue();
        if (current < minimumValue) {
            writeValue(minimumValue);
        }
    }

    private void writeValue(long value) throws PersistenceException {
        try {
            Files.write(filePath, String.valueOf(value).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new PersistenceException("Error al guardar la secuencia de guías.", ex);
        }
    }
}
