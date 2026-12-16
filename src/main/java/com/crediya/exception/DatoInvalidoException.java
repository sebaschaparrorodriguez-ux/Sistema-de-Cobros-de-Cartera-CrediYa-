package com.crediya.exception;

/**
 * Excepcion personalizada para datos que no son validos.
 *
 * POR QUE EXISTE:
 *   La Actividad 2 pide que registrarPrestamo() lance una excepcion
 *   personalizada llamada DatoInvalidoException cuando el monto o el plazo
 *   no son mayores que 0. Tambien la usamos en todas las demas validaciones
 *   del sistema para que los errores de datos se manejen igual en todos lados.
 *
 * COMO FUNCIONA:
 *   Se lanza con un mensaje que explica que dato esta mal, por ejemplo:
 *     throw new DatoInvalidoException("El monto debe ser mayor que 0");
 *   Como hereda de CrediYaException, el menu la atrapa y muestra el mensaje.
 *
 * EJEMPLOS DE CUANDO SE LANZA:
 *   - Monto o plazo del prestamo en 0 o negativo.
 *   - Correo sin @ o documento con letras.
 *   - Documento repetido.
 *   - Estado que no es "Activo", "Pagado" ni "Mora".
 *   - Abono mayor a lo que se debe.
 */
public class DatoInvalidoException extends CrediYaException {

    /**
     * @param mensaje explicacion de que dato esta mal y por que
     */
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
