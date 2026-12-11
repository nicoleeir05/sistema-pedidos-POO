package edu.ucab.app.model.estado;

/** Estado final: no permite ninguna operación. */
public class EstadoCancelado extends EstadoPedido {
    @Override
    public TipoEstado getTipo() { return TipoEstado.CANCELADO; }
}
