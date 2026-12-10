package edu.ucab.app.exception;

/** Se lanza al agregar a un pedido un producto que ya forma parte de él. */
public class ProductoRepetidoException extends NegocioException {
    public ProductoRepetidoException(String idProducto) {
        super("El producto '" + idProducto + "' ya está en el pedido");
    }
}
