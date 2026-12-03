package ec.edu.ups.expresscargo.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Identificable;

/**
 * Contrato genérico DAO para operaciones CRUD y consultas persistentes.
 *
 * @param <T>  tipo de entidad administrada
 * @param <ID> tipo del identificador único
 */
public interface GenericRepository<T extends Identificable<ID>, ID> {

    void save(T entity) throws PersistenceException;

    void update(T entity) throws PersistenceException;

    boolean deleteById(ID id) throws PersistenceException;

    Optional<T> findById(ID id) throws PersistenceException;

    List<T> findAll() throws PersistenceException;

    List<T> findBy(Predicate<T> predicate) throws PersistenceException;

    boolean existsById(ID id) throws PersistenceException;
}
