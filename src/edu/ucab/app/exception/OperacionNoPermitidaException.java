package edu.ucab.app.exception;

/** Se lanza cuando el estado actual del pedido no permite la operación pedida. */
public class OperacionNoPermitidaException extends NegocioException {
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
