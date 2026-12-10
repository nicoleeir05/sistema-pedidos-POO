package edu.ucab.app.exception;

/** Se lanza al registrar una entidad cuyo identificador ya está en uso. */
public class IdDuplicadoException extends NegocioException {
    public IdDuplicadoException(String tipo, String id) {
        super("Ya existe un " + tipo.toLowerCase() + " con id '" + id + "'");
    }
}
