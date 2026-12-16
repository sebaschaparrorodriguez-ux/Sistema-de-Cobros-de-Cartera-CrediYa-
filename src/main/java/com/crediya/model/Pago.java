package com.crediya.model;

import java.time.LocalDate;

/**
 * Pago (abono) que hace un cliente a uno de sus prestamos.
 *
 * POR QUE EXISTE:
 *   El modulo de pagos tiene que registrar cada abono y mostrar el historico.
 *   Cada objeto Pago es una fila de la tabla pagos.
 *
 * COMO FUNCIONA:
 *   Solo guarda los datos del abono (a que prestamo, cuando y cuanto).
 *   La logica de restar el abono al saldo esta en PagoService, no aqui.
 */
public class Pago {

    private int id;              // id del pago en la BD
    private int prestamoId;      // prestamo al que se le abona
    private LocalDate fechaPago; // dia en que se hizo el abono
    private double monto;        // plata abonada

    /**
     * Constructor completo: se usa cuando el pago viene de la BD.
     *
     * @param id         id del pago
     * @param prestamoId prestamo al que pertenece
     * @param fechaPago  fecha del abono
     * @param monto      valor abonado
     */
    public Pago(int id, int prestamoId, LocalDate fechaPago, double monto) {
        this.id = id;
        this.prestamoId = prestamoId;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    /**
     * Constructor para un pago nuevo (sin id).
     * Por que: el id lo asigna MySQL cuando se guarda.
     */
    public Pago(int prestamoId, LocalDate fechaPago, double monto) {
        this(0, prestamoId, fechaPago, monto);
    }

    /**
     * Linea que se guarda en pagos.txt.
     * Orden de columnas: id;prestamo_id;fecha_pago;monto
     */
    public String toLineaArchivo() {
        return id + ";" + prestamoId + ";" + fechaPago + ";" + monto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public double getMonto() {
        return monto;
    }

    /** Texto que se muestra al imprimir el pago (monto con formato de plata). */
    @Override
    public String toString() {
        return "Pago #" + id + " | Prestamo #" + prestamoId + " | Fecha: " + fechaPago
                + " | Monto: $" + String.format("%,.2f", monto);
    }
}
