package edu.ucab.app.console;

import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.PedidoService;
import edu.ucab.app.service.ProductoService;

/** Menú raíz **/
public class MenuPrincipal extends Menu {
    private final MenuClientes clientes;
    private final MenuProductos productos;
    private final MenuPedidos pedidos;
    private final MenuConsultas consultas;

    public MenuPrincipal(Entrada entrada,
                         ClienteService clientes,
                         ProductoService productos,
                         PedidoService pedidos) {
        super(entrada, "Sistema de Gestión de Pedidos y Entregas");
        this.clientes = new MenuClientes(entrada, clientes);
        this.productos = new MenuProductos(entrada, productos);
        this.pedidos = new MenuPedidos(entrada, pedidos);
        this.consultas = new MenuConsultas(entrada, pedidos);
    }

    @Override
    protected int cantidadOpciones() {
        return 5;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Clientes");
        System.out.println("2. Productos");
        System.out.println("3. Pedidos");
        System.out.println("4. Consultas");
        System.out.println("5. Salir");
    }

    @Override
    protected boolean ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> clientes.iniciar();
            case 2 -> productos.iniciar();
            case 3 -> pedidos.iniciar();
            case 4 -> consultas.iniciar();
            case 5 -> {
                System.out.println("Hasta luego.");
                return true;
            }
            default -> { }
        }
        return false;
    }
}
