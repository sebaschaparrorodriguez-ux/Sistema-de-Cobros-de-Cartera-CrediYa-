package com.crediya.ui;

import java.util.Scanner;

/**
 * Clase de ayuda para leer datos del teclado.
 * Si el usuario escribe algo que no es un numero, le volvemos a pedir el dato
 * en vez de que el programa se caiga.
 */
public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    // Lee un texto
    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        // Si ya no hay entrada (por ejemplo se cerro la consola), terminamos el programa
        if (!scanner.hasNextLine()) {
            System.out.println("\nNo hay mas entrada. Saliendo...");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    // Lee un numero entero, repite hasta que sea valido
    public int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("  -> Debe escribir un numero entero.");
            }
        }
    }

    // Lee un numero con decimales, repite hasta que sea valido
    public double leerDecimal(String mensaje) {
        while (true) {
            // permitimos escribir 2,5 o 2.5
            String texto = leerTexto(mensaje).replace(",", ".");
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("  -> Debe escribir un numero (ej: 1500000 o 2.5).");
            }
        }
    }

    // Pausa hasta que el usuario presione Enter
    public void pausa() {
        leerTexto("\nPresione Enter para continuar...");
    }

    // Imprime un titulo bonito
    public void titulo(String texto) {
        System.out.println();
        System.out.println("==========================================");
        System.out.println("  " + texto);
        System.out.println("==========================================");
    }

    // Mensajes de exito y error
    public void exito(String mensaje) {
        System.out.println("[OK] " + mensaje);
    }

    public void error(String mensaje) {
        System.out.println("[ERROR] " + mensaje);
    }
}
