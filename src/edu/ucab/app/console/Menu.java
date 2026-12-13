package edu.ucab.app.console;

import edu.ucab.app.exception.NegocioException;

import java.util.NoSuchElementException;

/**
 * Ciclo común de todos los menús (patrón Template Method)
 */
public abstract class Menu {
    protected final Entrada entrada;
    private final String titulo;

    protected Menu(Entrada entrada, String titulo) {
        this.entrada = entrada;
        this.titulo = titulo;
    }

    public final void iniciar() {
        boolean salir = false;
        while (!salir && !entrada.estaAgotada()) {
            System.out.println();
            System.out.println("=== " + titulo + " ===");
            mostrarOpciones();
            try {
                int opcion = entrada.leerOpcion("Opción: ", 1, cantidadOpciones());
                salir = ejecutar(opcion);
            } catch (NegocioException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                salir = true;
            }
        }
    }

    protected abstract int cantidadOpciones();

    protected abstract void mostrarOpciones();

    protected abstract boolean ejecutar(int opcion);
}
