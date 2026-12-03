package ec.edu.ups.expresscargo.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Identificable;

/**
 * Implementación genérica de persistencia basada en archivos de texto UTF-8.
 *
 * @param <T>  tipo de entidad
 * @param <ID> tipo del identificador
 */
public class FileGenericRepository<T extends Identificable<ID>, ID> implements GenericRepository<T, ID> {

    private final Path filePath;
    private final RecordMapper<T> mapper;

    public FileGenericRepository(Path filePath, RecordMapper<T> mapper) throws PersistenceException {
        this.filePath = Objects.requireNonNull(filePath, "La ruta del archivo es obligatoria.");
        this.mapper = Objects.requireNonNull(mapper, "El mapper es obligatorio.");
        ensureFileExists();
    }

    private void ensureFileExists() throws PersistenceException {
        try {
            Path parent = filePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }
        } catch (IOException ex) {
            throw new PersistenceException("No se pudo inicializar el archivo de datos: " + filePath, ex);
        }
    }

    @Override
    public synchronized void save(T entity) throws PersistenceException {
        if (entity == null || entity.getId() == null) {
            throw new PersistenceException("No se puede guardar una entidad nula o sin identificador.");
        }
        List<T> items = findAll();
        for (T existing : items) {
            if (Objects.equals(existing.getId(), entity.getId())) {
                throw new PersistenceException("Ya existe un registro con el identificador: " + entity.getId());
            }
        }
        items.add(entity);
        writeAll(items);
    }

    @Override
    public synchronized void update(T entity) throws PersistenceException {
        if (entity == null || entity.getId() == null) {
            throw new PersistenceException("No se puede actualizar una entidad nula o sin identificador.");
        }
        List<T> items = findAll();
        boolean updated = false;
        for (int i = 0; i < items.size(); i++) {
            if (Objects.equals(items.get(i).getId(), entity.getId())) {
                items.set(i, entity);
                updated = true;
                break;
            }
        }
        if (!updated) {
            throw new PersistenceException("No se encontró el registro a actualizar: " + entity.getId());
        }
        writeAll(items);
    }

    @Override
    public synchronized boolean deleteById(ID id) throws PersistenceException {
        List<T> items = findAll();
        boolean removed = items.removeIf(item -> Objects.equals(item.getId(), id));
        if (removed) {
            writeAll(items);
        }
        return removed;
    }

    @Override
    public synchronized Optional<T> findById(ID id) throws PersistenceException {
        if (id == null) {
            return Optional.empty();
        }
        for (T item : findAll()) {
            if (Objects.equals(item.getId(), id)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<T> findAll() throws PersistenceException {
        ensureFileExists();
        List<T> result = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line == null || line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }
                result.add(mapper.deserialize(line));
            }
        } catch (IOException ex) {
            throw new PersistenceException("Error al leer el archivo de datos: " + filePath.getFileName(), ex);
        }
        return result;
    }

    @Override
    public synchronized List<T> findBy(Predicate<T> predicate) throws PersistenceException {
        List<T> filtered = new ArrayList<>();
        for (T item : findAll()) {
            if (predicate.test(item)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    @Override
    public synchronized boolean existsById(ID id) throws PersistenceException {
        return findById(id).isPresent();
    }

    private void writeAll(List<T> items) throws PersistenceException {
        ensureFileExists();
        List<String> lines = new ArrayList<>(items.size());
        for (T item : items) {
            lines.add(mapper.serialize(item));
        }
        try {
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new PersistenceException("Error al escribir en el archivo de datos: " + filePath.getFileName(), ex);
        }
    }
}
