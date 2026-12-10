package edu.ucab.app.exception;

/** Se lanza cuando se busca un cliente, producto o pedido que no existe. */
public class EntidadNoEncontradaException extends NegocioException {
    public EntidadNoEncontradaException(String tipo, String id) {
        super(tipo + " con id '" + id + "' no existe");
    }
}
