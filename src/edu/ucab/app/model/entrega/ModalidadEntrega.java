package edu.ucab.app.model.entrega;

/**
 * Estrategia de cálculo del costo de entrega (patrón Strategy).
 * Para agregar una modalidad nueva basta con crear otra implementación.
 */
public interface ModalidadEntrega {
    String getNombre();

    double calcularCosto(double subtotal);
}
