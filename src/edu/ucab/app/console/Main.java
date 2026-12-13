package edu.ucab.app.console;

import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.Repositorio;
import edu.ucab.app.repository.RepositorioEnMemoria;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.PedidoService;
import edu.ucab.app.service.ProductoService;

/** Punto de entrada: arma los servicios, carga datos de ejemplo y abre el menú. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Repositorio<Cliente, String> repositorioClientes = new RepositorioEnMemoria<>();
        Repositorio<Producto, String> repositorioProductos = new RepositorioEnMemoria<>();
        Repositorio<Pedido, String> repositorioPedidos = new RepositorioEnMemoria<>();

        ClienteService clientes = new ClienteService(repositorioClientes);
        ProductoService productos = new ProductoService(repositorioProductos);
        PedidoService pedidos = new PedidoService(repositorioPedidos, clientes, productos);

        cargarDatosDeEjemplo(clientes, productos);

        Entrada entrada = new Entrada();
        new MenuPrincipal(entrada, clientes, productos, pedidos).iniciar();

        if (entrada.estaAgotada()) {
            System.out.println();
            System.out.println("Entrada finalizada. Hasta luego.");
        }
    }

    private static void cargarDatosDeEjemplo(ClienteService clientes, ProductoService productos) {
        clientes.registrar("C1", "Ana", "0414-1234567");
        clientes.registrar("C2", "Luis", "0424-7654321");

        productos.registrar("A1", "Lápiz", 2.0);
        productos.registrar("A2", "Cuaderno", 10.0);
        productos.registrar("A3", "Borrador", 1.5);
    }
}
