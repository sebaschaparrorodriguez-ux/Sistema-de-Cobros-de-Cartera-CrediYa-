package com.crediya.model;

import java.time.LocalDate;

/**
 * Pago (abono) que hace un cliente a uno de sus prestamos.
 */
public class Pago {

    private int id;
    private int prestamoId;
    private LocalDate fechaPago;
    private double monto;

    // Constructor completo (cuando viene de la BD)
    public Pago(int id, int prestamoId, LocalDate fechaPago, double monto) {
        this.id = id;
        this.prestamoId = prestamoId;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    // Constructor para un pago nuevo (la BD le asigna el id)
    public Pago(int prestamoId, LocalDate fechaPago, double monto) {
        this(0, prestamoId, fechaPago, monto);
    }

    // Linea que se guarda en pagos.txt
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

    @Override
    public String toString() {
        return "Pago #" + id + " | Prestamo #" + prestamoId + " | Fecha: " + fechaPago
                + " | Monto: $" + String.format("%,.2f", monto);
    }
}
