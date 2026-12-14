package com.crediya.model;

import com.crediya.calculo.CalculoInteres;
import com.crediya.calculo.InteresSimple;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Prestamo que CrediYa le da a un cliente.
 * Guarda que cliente lo pidio, que empleado lo aprobo, el monto,
 * el interes mensual, el numero de cuotas, la fecha y el saldo que falta.
 *
 * El calculo del interes se hace con una "estrategia" (patron Strategy),
 * asi si mañana cambian la formula solo se cambia la clase de calculo.
 */
public class Prestamo {

    private int id;
    private int clienteId;
    private int empleadoId;
    private double monto;          // plata que se le presta al cliente
    private double interes;        // porcentaje de interes mensual (ej: 2.5)
    private int cuotas;            // numero de meses para pagar
    private LocalDate fechaInicio;
    private EstadoPrestamo estado;
    private double saldoPendiente; // lo que le falta por pagar al cliente

    // Forma de calcular el interes. Por defecto usamos interes simple.
    private CalculoInteres calculoInteres = new InteresSimple();

    // Constructor completo (cuando el prestamo viene de la BD)
    public Prestamo(int id, int clienteId, int empleadoId, double monto, double interes, int cuotas,
                    LocalDate fechaInicio, EstadoPrestamo estado, double saldoPendiente) {
        this.id = id;
        this.clienteId = clienteId;
        this.empleadoId = empleadoId;
        this.monto = monto;
        this.interes = interes;
        this.cuotas = cuotas;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.saldoPendiente = saldoPendiente;
    }

    /**
     * Constructor para un prestamo NUEVO.
     * Arranca en PENDIENTE y el saldo pendiente es el total con intereses.
     */
    public Prestamo(int clienteId, int empleadoId, double monto, double interes, int cuotas, LocalDate fechaInicio) {
        this(0, clienteId, empleadoId, monto, interes, cuotas, fechaInicio, EstadoPrestamo.PENDIENTE, 0);
        this.saldoPendiente = getMontoTotal();
    }

    // ===== Calculos =====

    // Monto total que debe pagar el cliente (capital + intereses)
    public double getMontoTotal() {
        return calculoInteres.calcularMontoTotal(monto, interes, cuotas);
    }

    // Valor de cada cuota mensual
    public double getValorCuota() {
        return calculoInteres.calcularCuota(monto, interes, cuotas);
    }

    // Cuanto ha pagado el cliente hasta ahora
    public double getTotalPagado() {
        return redondear(getMontoTotal() - saldoPendiente);
    }

    // Fecha en la que se debe terminar de pagar (fecha inicio + numero de cuotas en meses)
    public LocalDate getFechaFin() {
        return fechaInicio.plusMonths(cuotas);
    }

    /**
     * Cuantas cuotas ya se deberian haber pagado a la fecha de hoy.
     * Ej: si el prestamo empezo hace 3 meses, ya se deben 3 cuotas.
     * Nunca puede ser mas que el numero total de cuotas.
     */
    public int getCuotasVencidas(LocalDate hoy) {
        long meses = ChronoUnit.MONTHS.between(fechaInicio, hoy);
        if (meses < 0) {
            return 0;
        }
        return (int) Math.min(meses, cuotas);
    }

    /**
     * Un prestamo esta VENCIDO cuando ya paso la fecha final
     * y todavia sigue pendiente (no lo han terminado de pagar).
     */
    public boolean estaVencido(LocalDate hoy) {
        return estado == EstadoPrestamo.PENDIENTE && hoy.isAfter(getFechaFin());
    }

    /**
     * Un prestamo esta EN MORA cuando el cliente ha pagado menos
     * de lo que deberia llevar pagado segun las cuotas que ya pasaron.
     */
    public boolean estaEnMora(LocalDate hoy) {
        if (estado == EstadoPrestamo.PAGADO) {
            return false;
        }
        double deberiaLlevarPagado = getCuotasVencidas(hoy) * getValorCuota();
        // restamos 1 peso de margen por los redondeos de las cuotas
        return getTotalPagado() < deberiaLlevarPagado - 1;
    }

    // Redondea a 2 decimales para que no salgan cosas como 99999.99999
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // Linea que se guarda en prestamos.txt
    public String toLineaArchivo() {
        return id + ";" + clienteId + ";" + empleadoId + ";" + monto + ";" + interes + ";" + cuotas + ";"
                + fechaInicio + ";" + estado + ";" + saldoPendiente;
    }

    // ===== Getters y Setters =====

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public double getMonto() {
        return monto;
    }

    public double getInteres() {
        return interes;
    }

    public int getCuotas() {
        return cuotas;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public void setEstado(EstadoPrestamo estado) {
        this.estado = estado;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        this.saldoPendiente = redondear(saldoPendiente);
    }

    public void setCalculoInteres(CalculoInteres calculoInteres) {
        this.calculoInteres = calculoInteres;
    }

    @Override
    public String toString() {
        return "Prestamo #" + id
                + " | Cliente ID: " + clienteId
                + " | Empleado ID: " + empleadoId
                + " | Monto: $" + String.format("%,.2f", monto)
                + " | Interes: " + interes + "% mensual"
                + " | Cuotas: " + cuotas + " de $" + String.format("%,.2f", getValorCuota())
                + " | Total: $" + String.format("%,.2f", getMontoTotal())
                + " | Saldo: $" + String.format("%,.2f", saldoPendiente)
                + " | Inicio: " + fechaInicio
                + " | Estado: " + estado;
    }
}
