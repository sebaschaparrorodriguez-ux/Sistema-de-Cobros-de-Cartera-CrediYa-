package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.PagoDAO;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.util.Validador;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Logica del modulo de pagos.
 * Registra abonos, actualiza el saldo del prestamo y muestra el historial.
 */
public class PagoService {

    private static final String ARCHIVO = "pagos.txt";
    private static final String ENCABEZADO = "id;prestamo_id;fecha_pago;monto";

    private final PagoDAO pagoDAO;
    private final PrestamoService prestamoService;
    private final GestorArchivos archivos;

    public PagoService(PagoDAO pagoDAO, PrestamoService prestamoService, GestorArchivos archivos) {
        this.pagoDAO = pagoDAO;
        this.prestamoService = prestamoService;
        this.archivos = archivos;
    }

    /**
     * Registra un abono a un prestamo.
     * - El prestamo debe existir y no estar "Pagado" (se puede abonar si esta Activo o en Mora).
     * - El abono no puede ser mayor a lo que se debe.
     * - Si con el abono el saldo queda en 0, el prestamo pasa a "Pagado".
     * - Si todavia debe, queda "Mora" si sigue atrasado o "Activo" si ya se puso al dia.
     */
    public Pago registrarAbono(int prestamoId, double monto) throws CrediYaException {
        Prestamo prestamo = prestamoService.buscar(prestamoId);

        // Validaciones
        if (prestamo.estaPagado()) {
            throw new DatoInvalidoException("El prestamo #" + prestamoId + " ya esta pagado");
        }
        Validador.positivo(monto, "monto del abono");
        if (monto > prestamo.getSaldoPendiente()) {
            throw new DatoInvalidoException("El abono ($" + String.format("%,.2f", monto)
                    + ") es mayor al saldo pendiente ($" + String.format("%,.2f", prestamo.getSaldoPendiente()) + ")");
        }

        // Calculamos el nuevo saldo
        double nuevoSaldo = Prestamo.redondear(prestamo.getSaldoPendiente() - monto);

        // Calculamos el nuevo estado con el saldo que va a quedar
        prestamo.setSaldoPendiente(nuevoSaldo);
        String nuevoEstado;
        if (nuevoSaldo <= 0) {
            nuevoEstado = Prestamo.PAGADO;       // ya no debe nada
        } else if (prestamo.estaEnMora(LocalDate.now())) {
            nuevoEstado = Prestamo.MORA;         // sigue atrasado
        } else {
            nuevoEstado = Prestamo.ACTIVO;       // esta al dia
        }

        // Guardamos el pago y actualizamos el prestamo en una sola transaccion
        Pago pago = new Pago(prestamoId, LocalDate.now(), monto);
        pagoDAO.registrarAbono(pago, nuevoSaldo, nuevoEstado);

        // Actualizamos los dos archivos porque cambiaron pagos y prestamos
        exportarArchivo();
        prestamoService.exportarArchivo();
        return pago;
    }

    /**
     * Historial de pagos de un prestamo, ordenado por fecha.
     */
    public List<Pago> historialPorPrestamo(int prestamoId) throws CrediYaException {
        prestamoService.buscar(prestamoId); // valida que el prestamo exista
        return pagoDAO.listar().stream()
                .filter(p -> p.getPrestamoId() == prestamoId)
                .sorted(Comparator.comparing(Pago::getFechaPago))
                .toList();
    }

    // Todos los pagos registrados
    public List<Pago> listar() throws CrediYaException {
        return pagoDAO.listar();
    }

    // Escribe todos los pagos en pagos.txt
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = pagoDAO.listar().stream()
                .map(Pago::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
