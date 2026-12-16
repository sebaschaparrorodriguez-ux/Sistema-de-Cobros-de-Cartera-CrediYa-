package com.crediya.calculo;

/**
 * Interfaz para calcular el interes de un prestamo (patron STRATEGY).
 *
 * POR QUE EXISTE:
 *   La formula del interes es una regla del negocio que puede cambiar
 *   (hoy es interes simple, mañana podria ser compuesto). Si la formula
 *   estuviera escrita dentro de Prestamo, habria que modificar esa clase cada
 *   vez. Con esta interfaz, Prestamo solo dice "calculame el total" y no le
 *   importa como se hace. Esto cumple el principio Abierto/Cerrado de SOLID:
 *   abierto para agregar nuevas formulas, cerrado para modificar Prestamo.
 *
 * COMO FUNCIONA:
 *   Cada forma de calcular interes es una clase que implementa estos dos
 *   metodos (por ahora solo existe InteresSimple). Prestamo guarda un objeto
 *   de tipo CalculoInteres y le delega los calculos.
 */
public interface CalculoInteres {

    /**
     * Calcula cuanto debe pagar en total el cliente (capital + intereses).
     *
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual (ej: 2.5)
     * @param plazoMeses     numero de meses del prestamo
     * @return el total a pagar
     */
    double calcularMontoTotal(double monto, double interesMensual, int plazoMeses);

    /**
     * Calcula el valor de cada cuota mensual.
     *
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses del prestamo
     * @return valor de una cuota
     */
    double calcularCuota(double monto, double interesMensual, int plazoMeses);
}
