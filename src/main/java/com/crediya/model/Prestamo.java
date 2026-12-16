package com.crediya.model;

import com.crediya.calculo.CalculoInteres;
import com.crediya.calculo.InteresSimple;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Prestamo que CrediYa le da a un cliente.
 *
 * Atributos que pide la actividad: id, clienteId, monto, interesMensual,
 * plazoMeses y estado ("Activo", "Pagado" o "Mora").
 *
 * Ademas guardamos el empleado que lo otorgo, la fecha de inicio y el saldo
 * pendiente, porque el modulo de pagos los necesita (asi la logica sigue
 * siendo coherente con los pagos que ya estaban implementados).
 */
public class Prestamo {

    // Valores posibles del estado (constantes para no escribir el texto a mano cada vez)
    public static final String ACTIVO = "Activo";
    public static final String PAGADO = "Pagado";
    public static final String MORA = "Mora";

    // ===== Atributos (todos privados: ENCAPSULAMIENTO) =====
    private int id;
    private int clienteId;
    private double monto;           // plata que se le presta al cliente
    private double interesMensual;  // porcentaje de interes mensual (ej: 2.5)
    private int plazoMeses;         // numero de meses para pagar
    private String estado;          // "Activo", "Pagado" o "Mora"

    // Datos extra que usa el modulo de pagos
    private int empleadoId;
    private LocalDate fechaInicio;
    private double saldoPendiente;  // lo que le falta por pagar al cliente

    // Forma de calcular el interes (patron Strategy). Por defecto interes simple.
    private CalculoInteres calculoInteres = new InteresSimple();

    // ===== Constructores =====

    /**
     * Constructor basico con los atributos que pide la actividad.
     * El prestamo arranca "Activo", con fecha de hoy y debiendo el total.
     */
    public Prestamo(int id, int clienteId, double monto, double interesMensual, int plazoMeses, String estado) {
        this.id = id;
        this.clienteId = clienteId;
        this.monto = monto;
        this.interesMensual = interesMensual;
        this.plazoMeses = plazoMeses;
        this.estado = estado;
        this.fechaInicio = LocalDate.now();
        this.saldoPendiente = calcularTotalAPagar();
    }

    /**
     * Constructor para un prestamo NUEVO que se crea desde el menu
     * (sin id porque MySQL lo genera con AUTO_INCREMENT).
     */
    public Prestamo(int clienteId, int empleadoId, double monto, double interesMensual, int plazoMeses) {
        this(0, clienteId, monto, interesMensual, plazoMeses, ACTIVO);
        this.empleadoId = empleadoId;
    }

    /**
     * Constructor completo: se usa cuando el prestamo viene de la base de datos.
     */
    public Prestamo(int id, int clienteId, int empleadoId, double monto, double interesMensual, int plazoMeses,
                    LocalDate fechaInicio, String estado, double saldoPendiente) {
        this(id, clienteId, monto, interesMensual, plazoMeses, estado);
        this.empleadoId = empleadoId;
        this.fechaInicio = fechaInicio;
        this.saldoPendiente = saldoPendiente;
    }

    // ===== Calculos =====

    /**
     * Monto total a pagar = monto + intereses.
     * Formula: total = monto + (monto * interesMensual/100 * plazoMeses)
     * El calculo lo hace la clase InteresSimple.
     */
    public double calcularTotalAPagar() {
        return calculoInteres.calcularMontoTotal(monto, interesMensual, plazoMeses);
    }

    // Valor de cada cuota mensual (total / plazo)
    public double getValorCuota() {
        return calculoInteres.calcularCuota(monto, interesMensual, plazoMeses);
    }

    // Cuanto ha pagado el cliente hasta ahora
    public double getTotalPagado() {
        return redondear(calcularTotalAPagar() - saldoPendiente);
    }

    // Fecha en la que se debe terminar de pagar (fecha inicio + plazo en meses)
    public LocalDate getFechaFin() {
        return fechaInicio.plusMonths(plazoMeses);
    }

    /**
     * Cuantas cuotas ya se deberian haber pagado a la fecha de hoy.
     * Ej: si el prestamo empezo hace 3 meses, ya se deben 3 cuotas.
     */
    public int getCuotasVencidas(LocalDate hoy) {
        long meses = ChronoUnit.MONTHS.between(fechaInicio, hoy);
        if (meses < 0) {
            return 0;
        }
        return (int) Math.min(meses, plazoMeses);
    }

    // Vencido = ya paso la fecha final y todavia no esta pagado
    public boolean estaVencido(LocalDate hoy) {
        return !estaPagado() && hoy.isAfter(getFechaFin());
    }

    /**
     * Calcula si el cliente esta atrasado: ha pagado menos de lo que
     * deberia llevar pagado segun las cuotas que ya pasaron.
     * Se usa para saber si el estado debe ser "Mora".
     */
    public boolean estaEnMora(LocalDate hoy) {
        if (estaPagado()) {
            return false;
        }
        double deberiaLlevarPagado = getCuotasVencidas(hoy) * getValorCuota();
        // 1 peso de margen por los redondeos de las cuotas
        return getTotalPagado() < deberiaLlevarPagado - 1;
    }

    // true si el estado es "Pagado"
    public boolean estaPagado() {
        return PAGADO.equalsIgnoreCase(estado);
    }

    /**
     * Revisa que un texto sea uno de los estados validos y lo devuelve bien escrito.
     * Ej: "activo" -> "Activo". Si no es valido devuelve null.
     */
    public static String normalizarEstado(String texto) {
        if (texto == null) {
            return null;
        }
        for (String valido : new String[]{ACTIVO, PAGADO, MORA}) {
            if (valido.equalsIgnoreCase(texto.trim())) {
                return valido;
            }
        }
        return null;
    }

    // Redondea a 2 decimales
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // Linea que se guarda en prestamos.txt
    public String toLineaArchivo() {
        return id + ";" + clienteId + ";" + empleadoId + ";" + monto + ";" + interesMensual + ";" + plazoMeses + ";"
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

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public double getInteresMensual() {
        return interesMensual;
    }

    public void setInteresMensual(double interesMensual) {
        this.interesMensual = interesMensual;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(int plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public void setEmpleadoId(int empleadoId) {
        this.empleadoId = empleadoId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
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

    /**
     * Muestra la informacion del prestamo como en el ejemplo de la actividad:
     * ID: 1 - Cliente: 5 - Monto: 500000.0 - Interés: 2.5% - Plazo: 6 meses - Total: 575000.0
     */
    @Override
    public String toString() {
        return "ID: " + id
                + " - Cliente: " + clienteId
                + " - Monto: " + monto
                + " - Interés: " + interesMensual + "%"
                + " - Plazo: " + plazoMeses + " meses"
                + " - Total: " + calcularTotalAPagar();
    }

    /**
     * Version mas completa para el menu (incluye empleado, cuota, saldo, fecha y estado).
     */
    public String toStringDetallado() {
        return toString()
                + " - Empleado: " + empleadoId
                + " - Cuota: " + String.format("%,.2f", getValorCuota())
                + " - Saldo: " + String.format("%,.2f", saldoPendiente)
                + " - Inicio: " + fechaInicio
                + " - Estado: " + estado;
    }
}
