package com.crediya.calculo;

/**
 * Calculo de interes SIMPLE mensual.
 *
 * Formula:
 *   intereses = monto * (interes / 100) * cuotas
 *   total     = monto + intereses
 *   cuota     = total / cuotas
 *
 * Ejemplo: 1.000.000 al 2% mensual en 12 cuotas
 *   intereses = 1.000.000 * 0.02 * 12 = 240.000
 *   total     = 1.240.000
 *   cuota     = 103.333,33
 */
public class InteresSimple implements CalculoInteres {

    @Override
    public double calcularMontoTotal(double monto, double interes, int cuotas) {
        double intereses = monto * (interes / 100) * cuotas;
        return redondear(monto + intereses);
    }

    @Override
    public double calcularCuota(double monto, double interes, int cuotas) {
        return redondear(calcularMontoTotal(monto, interes, cuotas) / cuotas);
    }

    // Deja el numero con 2 decimales
    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
