package edu.ucab.app.exception;

/** Se lanza al intentar confirmar un pedido sin productos. */
public class PedidoVacioException extends NegocioException {
    public PedidoVacioException() {
        super("No se puede confirmar un pedido vacío");
    }
}
