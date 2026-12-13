package edu.ucab.app.service;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.IdDuplicadoException;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.Repositorio;

import java.util.List;

/** Operaciones sobre productos. */
public class ProductoService {
    private final Repositorio<Producto, String> repositorio;

    public ProductoService(Repositorio<Producto, String> repositorio) {
        this.repositorio = repositorio;
    }

    public Producto registrar(String id, String descripcion, double precio) {
        Producto producto = new Producto(id, descripcion, precio); // valida antes de guardar
        if (repositorio.existe(producto.getId())) {
            throw new IdDuplicadoException("Producto", producto.getId());
        }
        repositorio.guardar(producto);
        return producto;
    }

    public Producto buscar(String id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Producto", id));
    }

    public List<Producto> listar() {
        return repositorio.listarTodos();
    }
}
