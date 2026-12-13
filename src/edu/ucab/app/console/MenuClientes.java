package edu.ucab.app.console;

import edu.ucab.app.model.Cliente;
import edu.ucab.app.service.ClienteService;

import java.util.List;

/** Operaciones de clientes. */
public class MenuClientes extends Menu {
    private final ClienteService clientes;

    public MenuClientes(Entrada entrada, ClienteService clientes) {
        super(entrada, "Clientes");
        this.clientes = clientes;
    }

    @Override
    protected int cantidadOpciones() {
        return 4;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Listar clientes");
        System.out.println("2. Registrar cliente");
        System.out.println("3. Buscar cliente");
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
        List<Cliente> lista = clientes.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        lista.forEach(System.out::println);
    }

    private void registrar() {
        String id = entrada.leerTexto("Id: ");
        String nombre = entrada.leerTexto("Nombre: ");
        String telefono = entrada.leerTextoOpcional("Teléfono (opcional): ");
        Cliente cliente = clientes.registrar(id, nombre, telefono);
        System.out.println("Cliente registrado: " + cliente);
    }

    private void buscar() {
        Cliente cliente = clientes.buscar(entrada.leerTexto("Id del cliente: "));
        System.out.println(cliente);
    }
}
