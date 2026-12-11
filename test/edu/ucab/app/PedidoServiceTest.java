package edu.ucab.app;

import edu.ucab.app.exception.*;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.entrega.EntregaEstandar;
import edu.ucab.app.model.entrega.EntregaExpress;
import edu.ucab.app.model.entrega.RetiroEnEstablecimiento;
import edu.ucab.app.model.estado.TipoEstado;
import edu.ucab.app.repository.RepositorioEnMemoria;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.PedidoService;
import edu.ucab.app.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PedidoServiceTest {
    private static final double DELTA = 0.0001;
    private PedidoService pedidos;

    @BeforeEach
    void preparar() {
        ClienteService clientes = new ClienteService(new RepositorioEnMemoria<>());
        ProductoService productos = new ProductoService(new RepositorioEnMemoria<>());
        pedidos = new PedidoService(new RepositorioEnMemoria<>(), clientes, productos);
        clientes.registrar("C1", "Ana");
        clientes.registrar("C2", "Luis");
        productos.registrar("A", "Lápiz", 2.0);
        productos.registrar("B", "Cuaderno", 10.0);
    }

    /** Pedido con productos y entrega, listo para confirmar. */
    private String pedidoListo() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.agregarProducto(id, "A", 1);
        pedidos.seleccionarEntrega(id, new RetiroEnEstablecimiento());
        return id;
    }

    // FR-03
    @Test
    void pedidoNuevoEmpiezaCreadoYVacio() {
        Pedido p = pedidos.crearPedido("C1");
        assertEquals(TipoEstado.CREADO, p.getEstado());
        assertTrue(p.estaVacio());
    }

    @Test
    void pedidoParaClienteInexistente() {
        assertThrows(EntidadNoEncontradaException.class, () -> pedidos.crearPedido("X"));
        assertTrue(pedidos.listarTodos().isEmpty());
    }

    @Test
    void cadaPedidoTieneIdUnico() {
        assertNotEquals(pedidos.crearPedido("C1").getId(), pedidos.crearPedido("C1").getId());
    }

    // FR-04
    @Test
    void agregaProductoConCantidad() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.agregarProducto(id, "A", 3);
        assertEquals(3, pedidos.buscar(id).getLineas().get(0).getCantidad());
    }

    @Test
    void rechazaProductoInexistente() {
        String id = pedidos.crearPedido("C1").getId();
        assertThrows(EntidadNoEncontradaException.class, () -> pedidos.agregarProducto(id, "Z", 1));
    }

    @Test
    void rechazaCantidadCeroONegativa() {
        String id = pedidos.crearPedido("C1").getId();
        assertThrows(DatoInvalidoException.class, () -> pedidos.agregarProducto(id, "A", 0));
        assertThrows(DatoInvalidoException.class, () -> pedidos.agregarProducto(id, "A", -2));
        assertTrue(pedidos.buscar(id).estaVacio());
    }

    @Test
    void rechazaProductoRepetido() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.agregarProducto(id, "A", 1);
        assertThrows(ProductoRepetidoException.class, () -> pedidos.agregarProducto(id, "A", 5));
        assertEquals(1, pedidos.buscar(id).getLineas().size());
    }

    // FR-05
    @Test
    void eliminaProducto() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.agregarProducto(id, "A", 1);
        pedidos.eliminarProducto(id, "A");
        assertFalse(pedidos.buscar(id).contieneProducto("A"));
    }

    @Test
    void rechazaEliminarProductoQueNoEsta() {
        String id = pedidos.crearPedido("C1").getId();
        assertThrows(EntidadNoEncontradaException.class, () -> pedidos.eliminarProducto(id, "A"));
    }

    @Test
    void noSeModificaUnPedidoConfirmadoProcesadoOCancelado() {
        String confirmado = pedidoListo();
        pedidos.confirmar(confirmado);
        String procesado = pedidoListo();
        pedidos.confirmar(procesado);
        pedidos.procesar(procesado);
        String cancelado = pedidoListo();
        pedidos.cancelar(cancelado);

        for (String id : new String[]{confirmado, procesado, cancelado}) {
            assertThrows(OperacionNoPermitidaException.class, () -> pedidos.agregarProducto(id, "B", 1));
            assertThrows(OperacionNoPermitidaException.class, () -> pedidos.eliminarProducto(id, "A"));
            assertThrows(OperacionNoPermitidaException.class,
                    () -> pedidos.seleccionarEntrega(id, new EntregaExpress()));
        }
    }

    // FR-06
    @Test
    void subtotal() {
        String id = pedidos.crearPedido("C1").getId();
        assertEquals(0, pedidos.buscar(id).getSubtotal(), DELTA);
        pedidos.agregarProducto(id, "A", 3);   // 6
        pedidos.agregarProducto(id, "B", 2);   // 20
        assertEquals(26, pedidos.buscar(id).getSubtotal(), DELTA);
        pedidos.eliminarProducto(id, "B");
        assertEquals(6, pedidos.buscar(id).getSubtotal(), DELTA);
    }

    // FR-07 y FR-08
    @Test
    void costoYTotalSegunModalidad() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.agregarProducto(id, "B", 10);  // subtotal 100
        Pedido p = pedidos.buscar(id);

        pedidos.seleccionarEntrega(id, new RetiroEnEstablecimiento());
        assertEquals(100, p.getTotal(), DELTA);
        pedidos.seleccionarEntrega(id, new EntregaEstandar());
        assertEquals(105, p.getTotal(), DELTA);
        pedidos.seleccionarEntrega(id, new EntregaExpress());
        assertEquals(15, p.getCostoEntrega(), DELTA);
        assertEquals(115, p.getTotal(), DELTA);
    }

    @Test
    void totalSeActualizaAlCambiarProductos() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.seleccionarEntrega(id, new EntregaExpress());
        pedidos.agregarProducto(id, "B", 10);
        assertEquals(115, pedidos.buscar(id).getTotal(), DELTA);
        pedidos.agregarProducto(id, "A", 10);  // subtotal 120 -> 10 + 6
        assertEquals(136, pedidos.buscar(id).getTotal(), DELTA);
    }

    @Test
    void rechazaModalidadNula() {
        String id = pedidos.crearPedido("C1").getId();
        assertThrows(DatoInvalidoException.class, () -> pedidos.seleccionarEntrega(id, null));
    }

    // FR-09
    @Test
    void confirmaPedidoValido() {
        String id = pedidoListo();
        pedidos.confirmar(id);
        assertEquals(TipoEstado.CONFIRMADO, pedidos.buscar(id).getEstado());
    }

    @Test
    void noConfirmaPedidoVacio() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.seleccionarEntrega(id, new EntregaEstandar());
        assertThrows(PedidoVacioException.class, () -> pedidos.confirmar(id));
    }

    @Test
    void noConfirmaSinModalidad() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.agregarProducto(id, "A", 1);
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.confirmar(id));
    }

    @Test
    void noConfirmaDosVecesNiCanceladoNiProcesado() {
        String id = pedidoListo();
        pedidos.confirmar(id);
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.confirmar(id));
        pedidos.procesar(id);
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.confirmar(id));

        String cancelado = pedidoListo();
        pedidos.cancelar(cancelado);
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.confirmar(cancelado));
    }

    // FR-10
    @Test
    void procesaSoloPedidosConfirmados() {
        String id = pedidoListo();
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.procesar(id));
        pedidos.confirmar(id);
        pedidos.procesar(id);
        assertEquals(TipoEstado.PROCESADO, pedidos.buscar(id).getEstado());
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.procesar(id));
    }

    // FR-11
    @Test
    void cancelaSoloEnCreado() {
        String creado = pedidoListo();
        pedidos.cancelar(creado);
        assertEquals(TipoEstado.CANCELADO, pedidos.buscar(creado).getEstado());
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.cancelar(creado));
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.procesar(creado));

        String confirmado = pedidoListo();
        pedidos.confirmar(confirmado);
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.cancelar(confirmado));

        pedidos.procesar(confirmado);
        assertThrows(OperacionNoPermitidaException.class, () -> pedidos.cancelar(confirmado));
    }

    @Test
    void cancelaPedidoVacio() {
        String id = pedidos.crearPedido("C1").getId();
        pedidos.cancelar(id);
        assertEquals(TipoEstado.CANCELADO, pedidos.buscar(id).getEstado());
    }

    // FR-12
    @Test
    void consultas() {
        String p1 = pedidoListo();                         // C1
        String p2 = pedidos.crearPedido("C2").getId();     // C2
        pedidos.confirmar(p1);

        assertEquals(p1, pedidos.buscar(p1).getId());
        assertEquals(2, pedidos.listarTodos().size());
        assertEquals(1, pedidos.listarPorCliente("C2").size());
        assertEquals(p2, pedidos.listarPorCliente("C2").get(0).getId());
        assertEquals(1, pedidos.listarPorEstado(TipoEstado.CONFIRMADO).size());
        assertEquals(1, pedidos.listarPorEstado(TipoEstado.CREADO).size());
        assertTrue(pedidos.listarPorEstado(TipoEstado.PROCESADO).isEmpty());
    }

    @Test
    void consultasInexistentes() {
        assertThrows(EntidadNoEncontradaException.class, () -> pedidos.buscar("P-99"));
        assertThrows(EntidadNoEncontradaException.class, () -> pedidos.listarPorCliente("X"));
    }

    @Test
    void lineasDelPedidoNoSePuedenModificarDesdeAfuera() {
        String id = pedidoListo();
        assertThrows(UnsupportedOperationException.class,
                () -> pedidos.buscar(id).getLineas().clear());
    }
}
