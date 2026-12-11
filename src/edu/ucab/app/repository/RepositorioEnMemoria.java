package edu.ucab.app.repository;

import edu.ucab.app.model.Identificable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Implementación en memoria: los datos viven solo mientras corre el programa. */
public class RepositorioEnMemoria<T extends Identificable<ID>, ID> implements Repositorio<T, ID> {
    private final Map<ID, T> datos = new LinkedHashMap<>();

    @Override
    public void guardar(T entidad) {
        datos.put(entidad.getId(), entidad);
    }

    @Override
    public Optional<T> buscarPorId(ID id) {
        return Optional.ofNullable(datos.get(id));
    }

    /** Devuelve una lista nueva para que las consultas no alteren el almacenamiento. */
    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public boolean existe(ID id) {
        return datos.containsKey(id);
    }
}
