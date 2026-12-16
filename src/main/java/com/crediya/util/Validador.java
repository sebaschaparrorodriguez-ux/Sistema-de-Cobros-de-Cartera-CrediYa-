package com.crediya.util;

import com.crediya.exception.DatoInvalidoException;

/**
 * Metodos para validar los datos antes de guardarlos.
 *
 * POR QUE EXISTE:
 *   Varios servicios hacen las mismas validaciones (que el nombre no este
 *   vacio, que el documento sea numerico, que el correo sea valido...).
 *   Si cada servicio las escribiera, habria codigo repetido. Aqui quedan en
 *   un solo lugar y se reutilizan.
 *
 * COMO FUNCIONA:
 *   Todos los metodos son static, asi se llaman directo con el nombre de la
 *   clase (Validador.correo(...)) sin crear un objeto. Si el dato esta bien no
 *   pasa nada; si esta mal se lanza DatoInvalidoException con el mensaje.
 */
public class Validador {

    /**
     * Constructor privado.
     * Por que: esta clase solo tiene metodos static, no tiene sentido crear
     * objetos de ella, asi que se bloquea el new.
     */
    private Validador() {
    }

    /**
     * Revisa que un texto no este vacio ni tenga solo espacios.
     *
     * @param valor texto a revisar
     * @param campo nombre del campo, para el mensaje de error
     * @throws DatoInvalidoException si el texto esta vacio
     */
    public static void noVacio(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo " + campo + " no puede estar vacio");
        }
    }

    /**
     * Revisa que el texto solo tenga numeros (se usa en documento y telefono).
     *
     * Como funciona: primero revisa que no este vacio y despues recorre cada
     * caracter; si encuentra uno que no es digito, lanza el error.
     *
     * @param valor texto a revisar
     * @param campo nombre del campo, para el mensaje de error
     * @throws DatoInvalidoException si esta vacio o tiene algo que no es numero
     */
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
     *
     * Por que sin expresion regular: una expresion regular mal hecha puede
     * tardar muchisimo con textos raros. Con indexOf es simple, rapido y facil
     * de entender.
     *
     * Como funciona:
     *   1. Debe tener una sola @ y no puede estar al inicio.
     *   2. Despues de la @ debe haber un punto, que no este pegado a la @
     *      ni sea el ultimo caracter.
     *   3. No puede tener espacios.
     *
     * @param correo correo a revisar
     * @throws DatoInvalidoException si el correo no tiene un formato valido
     */
    public static void correo(String correo) throws DatoInvalidoException {
        noVacio(correo, "correo");
        int arroba = correo.indexOf('@');
        boolean arrobaValida = arroba > 0 && arroba == correo.lastIndexOf('@');
        int punto = correo.lastIndexOf('.');
        boolean puntoValido = punto > arroba + 1 && punto < correo.length() - 1;

        if (!arrobaValida || !puntoValido || correo.contains(" ")) {
            throw new DatoInvalidoException("El correo '" + correo + "' no es valido");
        }
    }

    /**
     * Revisa que un numero sea mayor que cero (montos, salarios, abonos).
     *
     * @param valor numero a revisar
     * @param campo nombre del campo, para el mensaje de error
     * @throws DatoInvalidoException si el numero es 0 o negativo
     */
    public static void positivo(double valor, String campo) throws DatoInvalidoException {
        if (valor <= 0) {
            throw new DatoInvalidoException("El campo " + campo + " debe ser mayor que cero");
        }
    }
}
