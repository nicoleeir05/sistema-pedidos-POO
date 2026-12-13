package edu.ucab.app.service;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.IdDuplicadoException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.repository.Repositorio;

import java.util.List;

/** Operaciones sobre clientes. */
public class ClienteService {
    private final Repositorio<Cliente, String> repositorio;

    public ClienteService(Repositorio<Cliente, String> repositorio) {
        this.repositorio = repositorio;
    }

    public Cliente registrar(String id, String nombre, String telefono) {
        Cliente cliente = new Cliente(id, nombre, telefono);
        if (repositorio.existe(cliente.getId())) {
            throw new IdDuplicadoException("Cliente", cliente.getId());
        }
        repositorio.guardar(cliente);
        return cliente;
    }

    public Cliente registrar(String id, String nombre) {
        return registrar(id, nombre, "");
    }

    public Cliente buscar(String id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Cliente", id));
    }

    public List<Cliente> listar() {
        return repositorio.listarTodos();
    }
}
