package com.crediya.ui;

import com.crediya.exception.CrediYaException;

import java.util.List;

/**
 * Clase abstracta para los menus del programa (patron TEMPLATE METHOD).
 *
 * POR QUE EXISTE:
 *   Los seis menus funcionan igual: muestran un titulo y unas opciones, leen
 *   la opcion, la ejecutan, muestran el error si algo falla y repiten hasta
 *   que el usuario escoja 0. Si cada menu escribiera ese ciclo, habria el
 *   mismo codigo seis veces. Aqui se escribe una sola vez.
 *
 * COMO FUNCIONA (Template Method):
 *   - mostrar() es la "plantilla": tiene el ciclo completo.
 *   - Los pasos que cambian en cada menu son metodos abstractos
 *     (getTitulo, getOpciones, ejecutarOpcion) que cada hija implementa.
 *   - Tambien hay dos metodos con un comportamiento por defecto
 *     (getTextoSalida y pausarDespues) que una hija puede cambiar si quiere.
 *   Esto tambien es HERENCIA y POLIMORFISMO: el menu principal guarda los
 *   submenus como MenuBase y llama mostrar() sin saber cual es.
 */
public abstract class MenuBase {

    // Protected para que los menus hijos la puedan usar directamente
    protected final Consola consola;

    /**
     * @param consola consola compartida para leer y mostrar datos
     */
    public MenuBase(Consola consola) {
        this.consola = consola;
    }

    // ----- Pasos que cada menu hijo DEBE definir (metodos abstractos) -----

    /** Titulo que se muestra arriba del menu. */
    protected abstract String getTitulo();

    /** Textos de las opciones. La posicion 0 del arreglo es la opcion 1. */
    protected abstract String[] getOpciones();

    /**
     * Lo que hace el menu cuando se escoge una opcion.
     *
     * @param opcion numero escogido (ya validado entre 1 y la cantidad de opciones)
     * @throws CrediYaException si algo falla; mostrar() la atrapa y muestra el mensaje
     */
    protected abstract void ejecutarOpcion(int opcion) throws CrediYaException;

    // ----- Pasos con comportamiento por defecto (los hijos PUEDEN cambiarlos) -----

    /** Texto de la opcion 0. El menu principal lo cambia por "Salir". */
    protected String getTextoSalida() {
        return "Volver";
    }

    /** Si hay que esperar un Enter despues de cada opcion. El menu principal no lo necesita. */
    protected boolean pausarDespues() {
        return true;
    }

    /**
     * Ciclo del menu (el "template method").
     *
     * Como funciona, en cada vuelta:
     *   1. Imprime el titulo y las opciones numeradas, mas la opcion 0.
     *   2. Lee la opcion. Si es 0, sale del ciclo (vuelve al menu anterior).
     *   3. Si la opcion no existe, muestra un error y vuelve a empezar.
     *   4. Ejecuta la opcion dentro de un try-catch.
     *      Por que: asi cualquier error (dato invalido, MySQL apagado, etc.)
     *      se muestra como mensaje y el programa sigue funcionando.
     *   5. Espera un Enter (si el menu lo pide) para que se lea el resultado.
     */
    public void mostrar() {
        int opcion;
        do {
            // 1. Titulo y opciones
            consola.titulo(getTitulo());
            String[] opciones = getOpciones();
            for (int i = 0; i < opciones.length; i++) {
                System.out.println((i + 1) + ". " + opciones[i]);
            }
            System.out.println("0. " + getTextoSalida());

            // 2. Leer opcion
            opcion = consola.leerEntero("Escoja una opcion: ");
            if (opcion == 0) {
                break;
            }

            // 3. Opcion fuera de rango
            if (opcion < 0 || opcion > opciones.length) {
                consola.error("Opcion no valida");
                continue;
            }

            // 4. Ejecutar atrapando los errores para que el programa no se cierre
            try {
                ejecutarOpcion(opcion);
            } catch (CrediYaException e) {
                // Errores esperados: datos invalidos, ids que no existen, fallas de BD o archivos
                consola.error(e.getMessage());
            } catch (RuntimeException e) {
                // Errores que no esperabamos: se muestran y el programa sigue
                consola.error("Ocurrio un error inesperado: " + e.getMessage());
            }

            // 5. Pausa
            if (pausarDespues()) {
                consola.pausa();
            }
        } while (true);
    }

    /**
     * Imprime cada elemento de una lista, o un mensaje si esta vacia.
     *
     * Por que es generico (<T>): sirve para imprimir listas de empleados,
     * clientes, pagos o textos sin escribir un metodo para cada tipo.
     *
     * Como funciona: forEach con la referencia a metodo System.out::println
     * imprime cada elemento usando su toString(), y al final muestra el total.
     *
     * @param lista        lista a imprimir
     * @param mensajeVacio mensaje si la lista no tiene elementos
     * @param <T>          tipo de los elementos
     */
    protected <T> void imprimirLista(List<T> lista, String mensajeVacio) {
        if (lista.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        lista.forEach(System.out::println);
        System.out.println("Total: " + lista.size());
    }
}
