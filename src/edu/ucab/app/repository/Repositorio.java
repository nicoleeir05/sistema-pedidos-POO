package edu.ucab.app.repository;

import edu.ucab.app.model.Identificable;

import java.util.List;
import java.util.Optional;

/** Almacenamiento genérico de entidades identificables. */
public interface Repositorio<T extends Identificable<ID>, ID> {
    void guardar(T entidad);

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();

    boolean existe(ID id);
}
