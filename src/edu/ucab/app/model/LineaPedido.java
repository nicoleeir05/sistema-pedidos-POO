package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

/** Un producto dentro de un pedido junto con la cantidad solicitada. */
public class LineaPedido {
    private final Producto producto;
    private final int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        if (producto == null) {
            throw new DatoInvalidoException("El producto es obligatorio");
        }
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor que cero");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }

    @Override
    public String toString() {
        return String.format("%s x%d = %.2f", producto, cantidad, getSubtotal());
    }
}
