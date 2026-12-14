package com.crediya.exception;

/**
 * Se lanza cuando se busca algo por id y no existe.
 * Ejemplo: buscar el cliente con id 99 y que no este registrado.
 */
public class NoEncontradoException extends CrediYaException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
