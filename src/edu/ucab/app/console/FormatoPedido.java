package edu.ucab.app.console;

import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.LineaPedido;
import edu.ucab.app.model.entrega.ModalidadEntrega;

/** Presenta un pedido con sus productos y sus totales. */
public final class FormatoPedido {
    private FormatoPedido() { }

    public static void mostrar(Pedido pedido) {
        System.out.println("----------------------------------------");
        System.out.println("Pedido: " + pedido.getId());
        System.out.println("Cliente: " + pedido.getCliente());
        System.out.println("Estado: " + pedido.getEstado());
        System.out.println("Entrega: " + describirEntrega(pedido));
        System.out.println("Productos:");
        if (pedido.getLineas().isEmpty()) {
            System.out.println("  (sin productos)");
        } else {
            for (LineaPedido linea : pedido.getLineas()) {
                System.out.printf("  %s x%d = %.2f%n",
                        linea.getProducto(), linea.getCantidad(), linea.getSubtotal());
            }
        }
        System.out.printf("Subtotal: %.2f%n", pedido.getSubtotal());
        System.out.printf("Costo de entrega: %.2f%n", pedido.getCostoEntrega());
        System.out.printf("Total: %.2f%n", pedido.getTotal());
        System.out.println("----------------------------------------");
    }

    public static void mostrarResumen(Pedido pedido) {
        System.out.println(pedido);
    }

    private static String describirEntrega(Pedido pedido) {
        ModalidadEntrega modalidad = pedido.getModalidadEntrega();
        return modalidad == null ? "sin seleccionar" : modalidad.getNombre();
    }
}
