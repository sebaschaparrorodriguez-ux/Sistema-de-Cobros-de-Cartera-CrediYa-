package com.crediya.ui;

import java.util.Scanner;

/**
 * Clase de ayuda para leer datos del teclado y mostrar mensajes.
 *
 * POR QUE EXISTE:
 *   Leer numeros con Scanner es delicado: si el usuario escribe "abc" donde se
 *   esperaba un numero, el programa se cae con una excepcion. Esta clase
 *   envuelve el Scanner y vuelve a pedir el dato hasta que sea valido.
 *   Ademas, todos los menus comparten un solo Scanner (crear varios sobre
 *   System.in puede dar problemas).
 *
 * COMO FUNCIONA:
 *   Siempre lee lineas completas con nextLine() y despues las convierte al
 *   tipo que se necesite. Asi no quedan "Enter" sueltos en el buffer, que es
 *   un error muy comun al mezclar nextInt() con nextLine().
 */
public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Muestra un mensaje y lee una linea de texto.
     *
     * Como funciona: si ya no hay mas entrada (por ejemplo se cerro la consola
     * o se le pasaron los datos desde un archivo y se acabaron), termina el
     * programa en vez de lanzar un error.
     *
     * @param mensaje texto que se le muestra al usuario
     * @return lo que escribio el usuario, sin espacios al inicio ni al final
     */
    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        if (!scanner.hasNextLine()) {
            System.out.println("\nNo hay mas entrada. Saliendo...");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    /**
     * Lee un numero entero y lo repite hasta que sea valido.
     *
     * Como funciona: lee el texto e intenta convertirlo con Integer.parseInt.
     * Si falla (NumberFormatException), avisa y vuelve a preguntar.
     *
     * @param mensaje texto que se le muestra al usuario
     * @return el numero entero escrito
     */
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

    /**
     * Lee un numero con decimales y lo repite hasta que sea valido.
     *
     * Por que se cambia la coma por punto: en Colombia se escribe 2,5 pero Java
     * solo entiende 2.5. Asi el usuario puede escribir de las dos formas.
     *
     * @param mensaje texto que se le muestra al usuario
     * @return el numero escrito
     */
    public double leerDecimal(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje).replace(",", ".");
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("  -> Debe escribir un numero (ej: 1500000 o 2.5).");
            }
        }
    }

    /**
     * Espera a que el usuario presione Enter.
     * Por que: para que alcance a leer el resultado antes de que se vuelva a
     * imprimir el menu.
     */
    public void pausa() {
        leerTexto("\nPresione Enter para continuar...");
    }

    /**
     * Imprime un titulo entre lineas para separar cada pantalla.
     *
     * @param texto titulo a mostrar
     */
    public void titulo(String texto) {
        System.out.println();
        System.out.println("==========================================");
        System.out.println("  " + texto);
        System.out.println("==========================================");
    }

    /**
     * Muestra un mensaje de exito con el prefijo [OK].
     * Por que un prefijo: para que se distinga rapido de un error.
     */
    public void exito(String mensaje) {
        System.out.println("[OK] " + mensaje);
    }

    /**
     * Muestra un mensaje de error con el prefijo [ERROR].
     */
    public void error(String mensaje) {
        System.out.println("[ERROR] " + mensaje);
    }
}
