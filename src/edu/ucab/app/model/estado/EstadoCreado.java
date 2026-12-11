package edu.ucab.app.model.estado;

import edu.ucab.app.exception.OperacionNoPermitidaException;
import edu.ucab.app.exception.PedidoVacioException;
import edu.ucab.app.model.Pedido;

/** Estado inicial: permite modificar, confirmar y cancelar. */
public class EstadoCreado extends EstadoPedido {

    @Override
    public TipoEstado getTipo() { return TipoEstado.CREADO; }

    @Override
    public void validarModificacion() {
        // Permitido: no hace nada.
    }

    @Override
    public EstadoPedido confirmar(Pedido pedido) {
        if (pedido.estaVacio()) {
            throw new PedidoVacioException();
        }
        if (pedido.getModalidadEntrega() == null) {
            throw new OperacionNoPermitidaException(
                    "No se puede confirmar un pedido sin modalidad de entrega");
        }
        return new EstadoConfirmado();
    }

    @Override
    public EstadoPedido cancelar() {
        return new EstadoCancelado();
    }
}
