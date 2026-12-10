package edu.ucab.app.exception;

/**
 * Base de todos los errores de reglas del negocio.
 * La consola atrapa solo esta clase y muestra el mensaje, sin cerrar el programa.
 */
public abstract class NegocioException extends RuntimeException {
    protected NegocioException(String mensaje) {
        super(mensaje);
    }
}
