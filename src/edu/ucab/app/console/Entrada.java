package edu.ucab.app.console;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Entrada {
    private final Scanner scanner;
    private boolean agotada;

    public Entrada() {
        this.scanner = new Scanner(System.in);
    }

    /** Indica si ya no queda entrada disponible (por ejemplo, al usar una tubería). */
    public boolean estaAgotada() {
        return agotada;
    }

    public String leerTexto(String etiqueta) {
        while (true) {
            String valor = leerLinea(etiqueta);
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("El dato es obligatorio.");
        }
    }

    public String leerTextoOpcional(String etiqueta) {
        return leerLinea(etiqueta);
    }

    public int leerEntero(String etiqueta) {
        while (true) {
            String valor = leerTexto(etiqueta);
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Escriba un número entero válido.");
            }
        }
    }

    public int leerOpcion(String etiqueta, int minimo, int maximo) {
        while (true) {
            int opcion = leerEntero(etiqueta);
            if (opcion >= minimo && opcion <= maximo) {
                return opcion;
            }
            System.out.println("Opción inválida. Debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    public double leerDecimal(String etiqueta) {
        while (true) {
            String valor = leerTexto(etiqueta).replace(',', '.');
            try {
                double numero = Double.parseDouble(valor);
                if (Double.isFinite(numero)) {
                    return numero;
                }
                System.out.println("Escriba un número válido (ejemplo: 12,50).");
            } catch (NumberFormatException e) {
                System.out.println("Escriba un número válido (ejemplo: 12,50).");
            }
        }
    }

    private String leerLinea(String etiqueta) {
        System.out.print(etiqueta);
        if (!scanner.hasNextLine()) {
            agotada = true;
            throw new NoSuchElementException("Fin de la entrada");
        }
        return scanner.nextLine().trim();
    }
}
