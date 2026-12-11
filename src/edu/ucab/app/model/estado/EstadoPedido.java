package edu.ucab.app.model.estado;

import edu.ucab.app.exception.OperacionNoPermitidaException;
import edu.ucab.app.model.Pedido;

/**
 * Estado de un pedido (patrón State). Por defecto rechaza todas las operaciones;
 * cada subclase sobrescribe solo las que su estado permite.
 */
public abstract class EstadoPedido {

    public abstract TipoEstado getTipo();

    public void validarModificacion() {
        throw rechazo("modificar");
    }

    public EstadoPedido confirmar(Pedido pedido) {
        throw rechazo("confirmar");
    }

    public EstadoPedido procesar() {
        throw rechazo("procesar");
    }

    public EstadoPedido cancelar() {
        throw rechazo("cancelar");
    }

    protected OperacionNoPermitidaException rechazo(String operacion) {
        return new OperacionNoPermitidaException(
                "No se puede " + operacion + " un pedido en estado " + getTipo());
    }
}
