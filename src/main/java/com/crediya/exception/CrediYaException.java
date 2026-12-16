package com.crediya.exception;

/**
 * Excepcion general (base) del sistema CrediYa.
 *
 * POR QUE EXISTE:
 *   En el programa pueden fallar muchas cosas: un dato mal escrito, un id que
 *   no existe, MySQL apagado, un archivo que no se puede escribir...
 *   Si todas esas excepciones heredan de esta, los menus las pueden atrapar
 *   con un solo catch (CrediYaException e) y mostrar el mensaje sin que el
 *   programa se cierre.
 *
 * COMO FUNCIONA:
 *   Hereda de Exception, asi que es una excepcion "chequeada": Java obliga a
 *   que quien llame un metodo que la lanza la maneje o la declare con throws.
 *   Las excepciones mas especificas (DatoInvalidoException y
 *   NoEncontradoException) heredan de esta.
 */
public class CrediYaException extends Exception {

    /**
     * Crea la excepcion solo con un mensaje para el usuario.
     *
     * @param mensaje texto que explica que paso
     */
    public CrediYaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepcion guardando tambien el error original.
     *
     * Por que existe: cuando falla MySQL (SQLException) o un archivo (IOException)
     * los "envolvemos" en una CrediYaException con un mensaje mas claro, pero
     * guardamos la causa original por si hay que revisar el detalle tecnico.
     *
     * @param mensaje texto que explica que paso
     * @param causa   excepcion original que provoco el error
     */
    public CrediYaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
