package edu.ucab.app.exception;

/** Se lanza cuando un dato no cumple las reglas: precio, cantidad, campos vacíos. */
public class DatoInvalidoException extends NegocioException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
