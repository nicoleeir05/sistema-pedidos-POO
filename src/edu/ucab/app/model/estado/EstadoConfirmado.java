package edu.ucab.app.model.estado;

/** Pedido confirmado: solo puede procesarse. Ya no se modifica ni se cancela. */
public class EstadoConfirmado extends EstadoPedido {

    @Override
    public TipoEstado getTipo() { return TipoEstado.CONFIRMADO; }

    @Override
    public EstadoPedido procesar() {
        return new EstadoProcesado();
    }
}
