package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.ProductoRepetidoException;
import edu.ucab.app.model.entrega.ModalidadEntrega;
import edu.ucab.app.model.estado.EstadoCreado;
import edu.ucab.app.model.estado.EstadoPedido;
import edu.ucab.app.model.estado.TipoEstado;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pedido de un cliente. Protege sus propias reglas: antes de cada cambio
 * consulta a su estado actual (patrón State) si la operación está permitida.
 * Subtotal y total se calculan siempre, nunca se guardan, para que no queden inconsistentes.
 */
public class Pedido implements Identificable<String> {
    private final String id;
    private final Cliente cliente;
    private final Map<String, LineaPedido> lineas = new LinkedHashMap<>();
    private ModalidadEntrega modalidadEntrega;
    private EstadoPedido estado = new EstadoCreado();

    public Pedido(String id, Cliente cliente) {
        this.id = Validaciones.texto(id, "id");
        if (cliente == null) {
            throw new DatoInvalidoException("El pedido debe tener un cliente");
        }
        this.cliente = cliente;
    }

    public void agregarProducto(Producto producto, int cantidad) {
        estado.validarModificacion();
        if (producto != null && lineas.containsKey(producto.getId())) {
            throw new ProductoRepetidoException(producto.getId());
        }
        LineaPedido linea = new LineaPedido(producto, cantidad);
        lineas.put(producto.getId(), linea);
    }

    public void eliminarProducto(String idProducto) {
        estado.validarModificacion();
        if (lineas.remove(idProducto) == null) {
            throw new EntidadNoEncontradaException("Producto en el pedido " + id, idProducto);
        }
    }

    public void setModalidadEntrega(ModalidadEntrega modalidad) {
        estado.validarModificacion();
        if (modalidad == null) {
            throw new DatoInvalidoException("Debe indicar una modalidad de entrega");
        }
        this.modalidadEntrega = modalidad;
    }

    public void confirmar() { estado = estado.confirmar(this); }
    public void procesar()  { estado = estado.procesar(); }
    public void cancelar()  { estado = estado.cancelar(); }

    public double getSubtotal() {
        return lineas.values().stream().mapToDouble(LineaPedido::getSubtotal).sum();
    }

    public double getCostoEntrega() {
        return modalidadEntrega == null ? 0 : modalidadEntrega.calcularCosto(getSubtotal());
    }

    public double getTotal() {
        return getSubtotal() + getCostoEntrega();
    }

    public boolean estaVacio() { return lineas.isEmpty(); }
    public boolean contieneProducto(String idProducto) { return lineas.containsKey(idProducto); }

    /** Copia inmutable: quien la reciba no puede modificar el pedido sin pasar por sus reglas. */
    public List<LineaPedido> getLineas() { return List.copyOf(lineas.values()); }

    @Override
    public String getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public ModalidadEntrega getModalidadEntrega() { return modalidadEntrega; }
    public TipoEstado getEstado() { return estado.getTipo(); }

    @Override
    public String toString() {
        String entrega = modalidadEntrega == null ? "sin seleccionar" : modalidadEntrega.getNombre();
        return String.format("Pedido %s | Cliente: %s | Estado: %s | Entrega: %s | Total: %.2f",
                id, cliente.getNombre(), getEstado(), entrega, getTotal());
    }
}
