package com.crediya.exception;

/**
 * Excepcion para cuando se busca algo por id y no existe.
 *
 * POR QUE EXISTE:
 *   Buscar un cliente, empleado o prestamo que no existe no es un "dato mal
 *   escrito", es otro tipo de error. Tener una excepcion aparte deja claro
 *   que paso (ej: "No existe un cliente con id 99").
 *
 * COMO FUNCIONA:
 *   Los servicios la lanzan con orElseThrow(...) cuando el Optional que
 *   devuelve el DAO viene vacio. Hereda de CrediYaException, asi que el menu
 *   tambien la atrapa y muestra el mensaje.
 */
public class NoEncontradoException extends CrediYaException {

    /**
     * @param mensaje explicacion de que no se encontro
     */
    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
