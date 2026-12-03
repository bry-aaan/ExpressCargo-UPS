package ec.edu.ups.expresscargo.repository;

import ec.edu.ups.expresscargo.exception.PersistenceException;

/**
 * Estrategia genérica para serializar y deserializar entidades en líneas de archivo.
 *
 * @param <T> tipo de entidad
 */
public interface RecordMapper<T> {

    String serialize(T entity);

    T deserialize(String line) throws PersistenceException;
}
