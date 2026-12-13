package edu.ucab.app.model.entrega;

/** Entrega express: costo fijo de 10 más un recargo del 5 % del subtotal. */
public class EntregaExpress implements ModalidadEntrega {

    private static final double COSTO_FIJO = 10.0;
    private static final double RECARGO = 0.05;

    @Override
    public String getNombre() {
        return "Entrega express";
    }

    @Override
    public double calcularCosto(double subtotal) {
        return COSTO_FIJO + subtotal * RECARGO;
    }
}
