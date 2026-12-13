package edu.ucab.app.console;

import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.estado.TipoEstado;
import edu.ucab.app.service.PedidoService;

import java.util.List;

/** Consultas de pedidos sin alterar el estado del sistema. */
public class MenuConsultas extends Menu {
    private final PedidoService pedidos;

    public MenuConsultas(Entrada entrada, PedidoService pedidos) {
        super(entrada, "Consultas");
        this.pedidos = pedidos;
    }

    @Override
    protected int cantidadOpciones() {
        return 5;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Pedido por id");
        System.out.println("2. Todos los pedidos");
        System.out.println("3. Pedidos por cliente");
        System.out.println("4. Pedidos por estado");
        System.out.println("5. Volver");
    }

    @Override
    protected boolean ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> porId();
            case 2 -> todos();
            case 3 -> porCliente();
            case 4 -> porEstado();
            case 5 -> {
                return true;
            }
            default -> { }
        }
        return false;
    }

    private void porId() {
        FormatoPedido.mostrar(pedidos.buscar(entrada.leerTexto("Id del pedido: ")));
    }

    private void todos() {
        mostrarLista(pedidos.listarTodos(), "No hay pedidos registrados.");
    }

    private void porCliente() {
        String idCliente = entrada.leerTexto("Id del cliente: ");
        mostrarLista(pedidos.listarPorCliente(idCliente), "El cliente no tiene pedidos.");
    }

    private void porEstado() {
        System.out.println("Estados disponibles:");
        TipoEstado[] estados = TipoEstado.values();
        for (int i = 0; i < estados.length; i++) {
            System.out.println((i + 1) + ". " + estados[i]);
        }
        int opcion = entrada.leerOpcion("Estado: ", 1, estados.length);
        mostrarLista(pedidos.listarPorEstado(estados[opcion - 1]),
                "No hay pedidos en estado " + estados[opcion - 1] + ".");
    }

    private void mostrarLista(List<Pedido> lista, String mensajeVacio) {
        if (lista.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        lista.forEach(FormatoPedido::mostrarResumen);
    }
}
