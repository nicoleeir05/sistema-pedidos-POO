package edu.ucab.app.model.entrega;

/** Costo fijo de 5 unidades monetarias. */
public class EntregaEstandar implements ModalidadEntrega {
    private static final double COSTO_FIJO = 5;

    @Override
    public String getNombre() { return "Entrega estándar"; }

    @Override
    public double calcularCosto(double subtotal) { return COSTO_FIJO; }

    @Override
    public String toString() { return getNombre() + " (5.00)"; }
}
