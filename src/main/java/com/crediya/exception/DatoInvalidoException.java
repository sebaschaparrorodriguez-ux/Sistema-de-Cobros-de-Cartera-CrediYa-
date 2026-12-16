package com.crediya.exception;

/**
 * Se lanza cuando un dato que escribe el usuario no es valido.
 * Ejemplo: un monto negativo, un correo sin @ o un documento repetido.
 */
public class DatoInvalidoException extends CrediYaException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
