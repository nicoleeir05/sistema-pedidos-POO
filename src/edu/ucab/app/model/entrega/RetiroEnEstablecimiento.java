package edu.ucab.app.model.entrega;

/** El cliente retira el pedido personalmente: no tiene costo adicional. */
public class RetiroEnEstablecimiento implements ModalidadEntrega {

    @Override
    public String getNombre() {
        return "Retiro en establecimiento";
    }

    @Override
    public double calcularCosto(double subtotal) {
        return 0;
    }
}
