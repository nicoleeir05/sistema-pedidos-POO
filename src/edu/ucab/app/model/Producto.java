package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

/** Producto que puede formar parte de un pedido. Siempre tiene precio mayor que cero. */
public class Producto implements Identificable<String> {
    private final String id;
    private final String descripcion;
    private final double precio;

    public Producto(String id, String descripcion, double precio) {
        this.id = Validaciones.texto(id, "id");
        this.descripcion = Validaciones.texto(descripcion, "descripción");
        if (precio <= 0) {
            throw new DatoInvalidoException("El precio debe ser mayor que cero");
        }
        this.precio = precio;
    }

    @Override
    public String getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public double getPrecio() { return precio; }

    @Override
    public String toString() {
        return String.format("%s - %s (%.2f)", id, descripcion, precio);
    }
}
