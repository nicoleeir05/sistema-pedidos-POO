package edu.ucab.app.model;

/** Cliente de la empresa. Se identifica por un id único. */
public class Cliente implements Identificable<String> {
    private final String id;
    private final String nombre;
    private final String telefono;

    public Cliente(String id, String nombre, String telefono) {
        this.id = Validaciones.texto(id, "id");
        this.nombre = Validaciones.texto(nombre, "nombre");
        this.telefono = telefono == null ? "" : telefono.trim();
    }

    public Cliente(String id, String nombre) {
        this(id, nombre, "");
    }

    @Override
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }

    @Override
    public String toString() {
        return id + " - " + nombre + (telefono.isEmpty() ? "" : " (" + telefono + ")");
    }
}
