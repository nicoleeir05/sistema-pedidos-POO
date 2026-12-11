package edu.ucab.app.service;

import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.Producto;
import edu.ucab.app.model.entrega.ModalidadEntrega;
import edu.ucab.app.model.estado.TipoEstado;
import edu.ucab.app.repository.Repositorio;

import java.util.List;

/**
 * Coordina las operaciones sobre pedidos. Busca los objetos necesarios y delega
 * las reglas en el propio pedido y su estado, para que cada regla viva en un solo lugar.
 */
public class PedidoService {
    private final Repositorio<Pedido, String> pedidos;
    private final ClienteService clienteService;
    private final ProductoService productoService;
    private int siguienteNumero = 1;

    public PedidoService(Repositorio<Pedido, String> pedidos,
                         ClienteService clienteService,
                         ProductoService productoService) {
        this.pedidos = pedidos;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    public Pedido crearPedido(String idCliente) {
        Cliente cliente = clienteService.buscar(idCliente);
        Pedido pedido = new Pedido(generarId(), cliente);
        pedidos.guardar(pedido);
        return pedido;
    }

    public void agregarProducto(String idPedido, String idProducto, int cantidad) {
        Pedido pedido = buscar(idPedido);
        Producto producto = productoService.buscar(idProducto);
        pedido.agregarProducto(producto, cantidad);
    }

    public void eliminarProducto(String idPedido, String idProducto) {
        buscar(idPedido).eliminarProducto(idProducto);
    }

    public void seleccionarEntrega(String idPedido, ModalidadEntrega modalidad) {
        buscar(idPedido).setModalidadEntrega(modalidad);
    }

    public void confirmar(String idPedido) {
        buscar(idPedido).confirmar();
    }

    public void procesar(String idPedido) {
        buscar(idPedido).procesar();
    }

    public void cancelar(String idPedido) {
        buscar(idPedido).cancelar();
    }

    public Pedido buscar(String idPedido) {
        return pedidos.buscarPorId(idPedido)
                .orElseThrow(() -> new EntidadNoEncontradaException("Pedido", idPedido));
    }

    public List<Pedido> listarTodos() {
        return pedidos.listarTodos();
    }

    public List<Pedido> listarPorCliente(String idCliente) {
        clienteService.buscar(idCliente); // informa si el cliente no existe
        return pedidos.listarTodos().stream()
                .filter(p -> p.getCliente().getId().equals(idCliente))
                .toList();
    }

    public List<Pedido> listarPorEstado(TipoEstado estado) {
        return pedidos.listarTodos().stream()
                .filter(p -> p.getEstado() == estado)
                .toList();
    }

    private String generarId() {
        String id;
        do {
            id = "P-" + siguienteNumero++;
        } while (pedidos.existe(id));
        return id;
    }
}
