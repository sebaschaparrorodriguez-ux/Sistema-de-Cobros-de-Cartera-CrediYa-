package com.crediya.calculo;

/**
 * Calculo de interes SIMPLE mensual (implementacion de CalculoInteres).
 *
 * POR QUE EXISTE:
 *   Es la formula que usa CrediYa y la que sugiere la Actividad 2. En el
 *   interes simple el interes se calcula siempre sobre el monto prestado
 *   (no sobre el interes acumulado), asi que es facil de entender para el cliente.
 *
 * COMO FUNCIONA:
 *   intereses = monto * (interesMensual / 100) * plazoMeses
 *   total     = monto + intereses
 *   cuota     = total / plazoMeses
 *
 *   Ejemplo: 500.000 al 2.5% mensual por 6 meses
 *     intereses = 500.000 * 0.025 * 6 = 75.000
 *     total     = 575.000
 *     cuota     = 95.833,33
 */
public class InteresSimple implements CalculoInteres {

    /**
     * Aplica la formula del interes simple para sacar el total.
     *
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses
     * @return total a pagar redondeado a 2 decimales
     */
    @Override
    public double calcularMontoTotal(double monto, double interesMensual, int plazoMeses) {
        // Se divide entre 100 porque el interes viene como porcentaje (2.5 = 2.5%)
        double intereses = monto * (interesMensual / 100) * plazoMeses;
        return redondear(monto + intereses);
    }

    /**
     * Reparte el total en cuotas iguales.
     *
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses
     * @return valor de una cuota redondeado a 2 decimales
     */
    @Override
    public double calcularCuota(double monto, double interesMensual, int plazoMeses) {
        return redondear(calcularMontoTotal(monto, interesMensual, plazoMeses) / plazoMeses);
    }

    /**
     * Deja el numero con 2 decimales (multiplica por 100, redondea y divide por 100).
     * Por que: para plata solo nos interesan los centavos, no 10 decimales.
     */
    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
