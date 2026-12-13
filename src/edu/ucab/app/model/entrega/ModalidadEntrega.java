package edu.ucab.app.model.entrega;

// Estrategia de cálculo del costo de entrega (patrón Strategy).
public interface ModalidadEntrega {

    String getNombre();

    double calcularCosto(double subtotal);
}
