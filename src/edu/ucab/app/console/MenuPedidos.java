package edu.ucab.app.console;

import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.entrega.EntregaEstandar;
import edu.ucab.app.model.entrega.EntregaExpress;
import edu.ucab.app.model.entrega.ModalidadEntrega;
import edu.ucab.app.model.entrega.RetiroEnEstablecimiento;
import edu.ucab.app.service.PedidoService;

/** Operaciones sobre pedidos */
public class MenuPedidos extends Menu {
    private final PedidoService pedidos;

    public MenuPedidos(Entrada entrada, PedidoService pedidos) {
        super(entrada, "Pedidos");
        this.pedidos = pedidos;
    }

    @Override
    protected int cantidadOpciones() {
        return 9;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Crear pedido");
        System.out.println("2. Agregar producto");
        System.out.println("3. Eliminar producto");
        System.out.println("4. Seleccionar entrega");
        System.out.println("5. Confirmar pedido");
        System.out.println("6. Procesar pedido");
        System.out.println("7. Cancelar pedido");
        System.out.println("8. Ver pedido");
        System.out.println("9. Volver");
    }

    @Override
    protected boolean ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> crear();
            case 2 -> agregarProducto();
            case 3 -> eliminarProducto();
            case 4 -> seleccionarEntrega();
            case 5 -> confirmar();
            case 6 -> procesar();
            case 7 -> cancelar();
            case 8 -> ver();
            case 9 -> {
                return true;
            }
            default -> { }
        }
        return false;
    }

    private void crear() {
        String idCliente = entrada.leerTexto("Id del cliente: ");
        Pedido pedido = pedidos.crearPedido(idCliente);
        System.out.println("Pedido creado: " + pedido.getId()
                + " para " + pedido.getCliente().getNombre());
    }

    private void agregarProducto() {
        String idPedido = entrada.leerTexto("Id del pedido: ");
        String idProducto = entrada.leerTexto("Id del producto: ");
        int cantidad = entrada.leerEntero("Cantidad: ");
        pedidos.agregarProducto(idPedido, idProducto, cantidad);
        Pedido pedido = pedidos.buscar(idPedido);
        System.out.printf("Producto agregado. Subtotal: %.2f | Total: %.2f%n",
                pedido.getSubtotal(), pedido.getTotal());
    }

    private void eliminarProducto() {
        String idPedido = entrada.leerTexto("Id del pedido: ");
        String idProducto = entrada.leerTexto("Id del producto: ");
        pedidos.eliminarProducto(idPedido, idProducto);
        Pedido pedido = pedidos.buscar(idPedido);
        System.out.printf("Producto eliminado. Subtotal: %.2f | Total: %.2f%n",
                pedido.getSubtotal(), pedido.getTotal());
    }

    private void seleccionarEntrega() {
        String idPedido = entrada.leerTexto("Id del pedido: ");
        System.out.println("Modalidades disponibles:");
        System.out.println("1. Retiro en establecimiento (sin costo)");
        System.out.println("2. Entrega estándar (5.00)");
        System.out.println("3. Entrega express (10.00 + 5% del subtotal)");
        int opcion = entrada.leerOpcion("Modalidad: ", 1, 3);
        ModalidadEntrega modalidad = switch (opcion) {
            case 1 -> new RetiroEnEstablecimiento();
            case 2 -> new EntregaEstandar();
            default -> new EntregaExpress();
        };
        pedidos.seleccionarEntrega(idPedido, modalidad);
        Pedido pedido = pedidos.buscar(idPedido);
        System.out.printf("Entrega seleccionada: %s | Total: %.2f%n",
                modalidad.getNombre(), pedido.getTotal());
    }

    private void confirmar() {
        String idPedido = entrada.leerTexto("Id del pedido: ");
        pedidos.confirmar(idPedido);
        System.out.println("Pedido confirmado. Estado: " + pedidos.buscar(idPedido).getEstado());
    }

    private void procesar() {
        String idPedido = entrada.leerTexto("Id del pedido: ");
        pedidos.procesar(idPedido);
        System.out.println("Pedido procesado. Estado: " + pedidos.buscar(idPedido).getEstado());
    }

    private void cancelar() {
        String idPedido = entrada.leerTexto("Id del pedido: ");
        pedidos.cancelar(idPedido);
        System.out.println("Pedido cancelado. Estado: " + pedidos.buscar(idPedido).getEstado());
    }

    private void ver() {
        FormatoPedido.mostrar(pedidos.buscar(entrada.leerTexto("Id del pedido: ")));
    }
}
