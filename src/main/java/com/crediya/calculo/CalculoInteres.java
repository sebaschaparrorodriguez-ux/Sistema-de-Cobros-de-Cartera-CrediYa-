package com.crediya.calculo;

/**
 * Interfaz para calcular el interes de un prestamo (patron STRATEGY).
 * Cualquier forma de calcular interes debe implementar estos dos metodos.
 * Asi la clase Prestamo no depende de una formula fija (principio Abierto/Cerrado de SOLID).
 */
public interface CalculoInteres {

    /**
     * Calcula cuanto debe pagar en total el cliente.
     * @param monto   plata prestada
     * @param interes porcentaje de interes mensual
     * @param cuotas  numero de meses
     */
    double calcularMontoTotal(double monto, double interes, int cuotas);

    /**
     * Calcula el valor de cada cuota mensual.
     */
    double calcularCuota(double monto, double interes, int cuotas);
}
