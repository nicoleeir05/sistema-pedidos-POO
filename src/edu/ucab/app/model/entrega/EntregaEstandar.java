package edu.ucab.app.model.entrega;

/** Entrega estándar: costo fijo de 5 unidades monetarias. */
public class EntregaEstandar implements ModalidadEntrega {

    private static final double COSTO_FIJO = 5.0;

    @Override
    public String getNombre() {
        return "Entrega estándar";
    }

    @Override
    public double calcularCosto(double subtotal) {
        return COSTO_FIJO;
    }
}
