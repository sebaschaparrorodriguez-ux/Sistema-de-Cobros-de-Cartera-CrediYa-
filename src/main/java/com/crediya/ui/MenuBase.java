package com.crediya.ui;

import com.crediya.exception.CrediYaException;

import java.util.List;

/**
 * Clase abstracta para todos los menus del programa.
 *
 * Usa el patron TEMPLATE METHOD: el metodo mostrar() tiene el ciclo
 * que se repite en todos los menus (imprimir opciones, leer opcion,
 * manejar errores) y cada menu hijo solo implementa lo que cambia:
 * su titulo, sus opciones y que hace cada opcion.
 */
public abstract class MenuBase {

    protected final Consola consola;

    public MenuBase(Consola consola) {
        this.consola = consola;
    }

    // Lo que cada menu hijo debe definir (POLIMORFISMO)
    protected abstract String getTitulo();

    protected abstract String[] getOpciones();

    protected abstract void ejecutarOpcion(int opcion) throws CrediYaException;

    // Texto de la opcion 0. El menu principal lo cambia por "Salir".
    protected String getTextoSalida() {
        return "Volver";
    }

    // Si hay que esperar un Enter despues de cada opcion. El menu principal no lo necesita.
    protected boolean pausarDespues() {
        return true;
    }

    /**
     * Ciclo del menu. Se repite hasta que el usuario escoja 0 (volver/salir).
     */
    public void mostrar() {
        int opcion;
        do {
            consola.titulo(getTitulo());
            String[] opciones = getOpciones();
            for (int i = 0; i < opciones.length; i++) {
                System.out.println((i + 1) + ". " + opciones[i]);
            }
            System.out.println("0. " + getTextoSalida());
            opcion = consola.leerEntero("Escoja una opcion: ");

            if (opcion == 0) {
                break;
            }
            if (opcion < 0 || opcion > opciones.length) {
                consola.error("Opcion no valida");
                continue;
            }

            // Aqui atrapamos los errores para que el programa no se cierre
            try {
                ejecutarOpcion(opcion);
            } catch (CrediYaException e) {
                consola.error(e.getMessage());
            } catch (RuntimeException e) {
                // Por si pasa un error que no esperabamos, mostramos el mensaje y seguimos
                consola.error("Ocurrio un error inesperado: " + e.getMessage());
            }
            if (pausarDespues()) {
                consola.pausa();
            }
        } while (true);
    }

    // Imprime una lista, o un mensaje si esta vacia (sirve para cualquier tipo gracias a <T>)
    protected <T> void imprimirLista(List<T> lista, String mensajeVacio) {
        if (lista.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        lista.forEach(System.out::println); // referencia a metodo
        System.out.println("Total: " + lista.size());
    }
}
