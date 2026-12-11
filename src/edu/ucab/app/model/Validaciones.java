package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

/** Validaciones comunes del modelo. */
final class Validaciones {
    private Validaciones() { }

    static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo '" + campo + "' es obligatorio");
        }
        return valor.trim();
    }
}
