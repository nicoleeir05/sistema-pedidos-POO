package edu.ucab.app.model.entrega;

/**
 * Estrategia de cálculo del costo de entrega (patrón Strategy).
 * El pedido delega aquí el costo, así se pueden agregar modalidades nuevas
 * sin modificar la clase Pedido.
 */
public interface ModalidadEntrega {

    /** Nombre que se muestra al usuario. */
    String getNombre();

    /** Costo de entrega para un pedido con el subtotal indicado. */
    double calcularCosto(double subtotal);
}
