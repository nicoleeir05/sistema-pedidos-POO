package edu.ucab.app.model.entrega;

/** El cliente retira personalmente el pedido. Sin costo. */
public class RetiroEnEstablecimiento implements ModalidadEntrega {
    @Override
    public String getNombre() { return "Retiro en establecimiento"; }

    @Override
    public double calcularCosto(double subtotal) { return 0; }

    @Override
    public String toString() { return getNombre() + " (sin costo)"; }
}
