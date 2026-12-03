package ec.edu.ups.expresscargo.model;

/**
 * Contrato genérico para entidades identificables persistidas en repositorios.
 *
 * @param <ID> tipo del identificador único de la entidad
 */
public interface Identificable<ID> {

    ID getId();
}
