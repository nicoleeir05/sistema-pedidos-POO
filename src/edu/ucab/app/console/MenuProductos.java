package edu.ucab.app.console;

import edu.ucab.app.model.Producto;
import edu.ucab.app.service.ProductoService;

import java.util.List;

/** Operaciones de productos. */
public class MenuProductos extends Menu {
    private final ProductoService productos;

    public MenuProductos(Entrada entrada, ProductoService productos) {
        super(entrada, "Productos");
        this.productos = productos;
    }

    @Override
    protected int cantidadOpciones() {
        return 4;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Listar productos");
        System.out.println("2. Registrar producto");
        System.out.println("3. Buscar producto");
        System.out.println("4. Volver");
    }

    @Override
    protected boolean ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> listar();
            case 2 -> registrar();
            case 3 -> buscar();
            case 4 -> {
                return true;
            }
            default -> { }
        }
        return false;
    }

    private void listar() {
        List<Producto> lista = productos.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        lista.forEach(System.out::println);
    }

    private void registrar() {
        String id = entrada.leerTexto("Id: ");
        String descripcion = entrada.leerTexto("Descripción: ");
        double precio = entrada.leerDecimal("Precio: ");
        Producto producto = productos.registrar(id, descripcion, precio);
        System.out.println("Producto registrado: " + producto);
    }

    private void buscar() {
        Producto producto = productos.buscar(entrada.leerTexto("Id del producto: "));
        System.out.println(producto);
    }
}
