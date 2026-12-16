package com.crediya.util;

import com.crediya.exception.DatoInvalidoException;

/**
 * Metodos para validar los datos antes de guardarlos.
 * Si un dato esta mal se lanza DatoInvalidoException con el mensaje del error.
 */
public class Validador {

    // Constructor privado porque solo usamos los metodos static
    private Validador() {
    }

    // Revisa que un texto no este vacio
    public static void noVacio(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo " + campo + " no puede estar vacio");
        }
    }

    // Revisa que el documento o telefono solo tenga numeros
    public static void soloNumeros(String valor, String campo) throws DatoInvalidoException {
        noVacio(valor, campo);
        for (char c : valor.toCharArray()) {
            if (!Character.isDigit(c)) {
                throw new DatoInvalidoException("El campo " + campo + " solo puede tener numeros");
            }
        }
    }

    /**
     * Revisa que el correo tenga forma de correo: algo@algo.algo
     * Lo hacemos con indexOf en vez de una expresion regular para que sea simple y rapido.
     */
    public static void correo(String correo) throws DatoInvalidoException {
        noVacio(correo, "correo");
        int arroba = correo.indexOf('@');
        // debe tener una sola @ y no puede estar al inicio
        boolean arrobaValida = arroba > 0 && arroba == correo.lastIndexOf('@');
        // despues de la @ debe haber un punto que no este pegado a la @ ni al final
        int punto = correo.lastIndexOf('.');
        boolean puntoValido = punto > arroba + 1 && punto < correo.length() - 1;

        if (!arrobaValida || !puntoValido || correo.contains(" ")) {
            throw new DatoInvalidoException("El correo '" + correo + "' no es valido");
        }
    }

    // Revisa que un numero sea mayor que cero
    public static void positivo(double valor, String campo) throws DatoInvalidoException {
        if (valor <= 0) {
            throw new DatoInvalidoException("El campo " + campo + " debe ser mayor que cero");
        }
    }
}
