package edu.ucab.app;

import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.IdDuplicadoException;
import edu.ucab.app.repository.RepositorioEnMemoria;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteProductoServiceTest {
    private ClienteService clientes;
    private ProductoService productos;

    @BeforeEach
    void preparar() {
        clientes = new ClienteService(new RepositorioEnMemoria<>());
        productos = new ProductoService(new RepositorioEnMemoria<>());
    }

    // FR-01
    @Test
    void registraYConsultaClientes() {
        clientes.registrar("C1", "Ana");
        clientes.registrar("C2", "Luis");
        assertEquals(2, clientes.listar().size());
        assertEquals("Ana", clientes.buscar("C1").getNombre());
    }

    @Test
    void rechazaClienteDuplicado() {
        clientes.registrar("C1", "Ana");
        assertThrows(IdDuplicadoException.class, () -> clientes.registrar("C1", "Otra"));
        assertEquals(1, clientes.listar().size());
    }

    @Test
    void rechazaClienteSinNombre() {
        assertThrows(DatoInvalidoException.class, () -> clientes.registrar("C1", " "));
    }

    @Test
    void clienteInexistente() {
        assertThrows(EntidadNoEncontradaException.class, () -> clientes.buscar("X"));
    }

    // FR-02
    @Test
    void registraYConsultaProductos() {
        productos.registrar("A", "Lápiz", 2.0);
        assertEquals(1, productos.listar().size());
        assertEquals(2.0, productos.buscar("A").getPrecio());
    }

    @Test
    void rechazaProductoDuplicado() {
        productos.registrar("A", "Lápiz", 2.0);
        assertThrows(IdDuplicadoException.class, () -> productos.registrar("A", "Otro", 3.0));
    }

    @Test
    void rechazaPrecioCeroONegativoYNoLoGuarda() {
        assertThrows(DatoInvalidoException.class, () -> productos.registrar("A", "Lápiz", 0));
        assertThrows(DatoInvalidoException.class, () -> productos.registrar("B", "Goma", -1));
        assertTrue(productos.listar().isEmpty());
    }

    @Test
    void consultaNoAlteraElEstadoInterno() {
        clientes.registrar("C1", "Ana");
        clientes.listar().clear();
        assertEquals(1, clientes.listar().size());
    }
}
