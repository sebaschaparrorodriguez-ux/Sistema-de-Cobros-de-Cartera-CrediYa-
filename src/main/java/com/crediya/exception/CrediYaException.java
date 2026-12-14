package com.crediya.exception;

/**
 * Excepcion general del sistema CrediYa.
 * Todas las excepciones propias del programa heredan de esta,
 * asi en el menu podemos atraparlas todas con un solo catch.
 */
public class CrediYaException extends Exception {

    public CrediYaException(String mensaje) {
        super(mensaje);
    }

    // Este constructor guarda tambien el error original (por ejemplo un SQLException)
    public CrediYaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
