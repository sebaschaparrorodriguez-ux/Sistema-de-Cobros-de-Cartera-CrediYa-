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
 *
 * POR QUE EXISTE:
 *   El enunciado pide registrar abonos, actualizar el saldo pendiente y mostrar
 *   el historico de pagos. Aqui estan las reglas de cuando se acepta un abono
 *   y como queda el prestamo despues.
 *
 * COMO FUNCIONA:
 *   Usa PrestamoService para consultar el prestamo, PagoDAO para guardar el
 *   abono (en una transaccion) y GestorArchivos para actualizar pagos.txt.
 */
public class PagoService {

    // Nombre del archivo y su primera linea
    private static final String ARCHIVO = "pagos.txt";
    private static final String ENCABEZADO = "id;prestamo_id;fecha_pago;monto";

    private final PagoDAO pagoDAO;
    private final PrestamoService prestamoService;
    private final GestorArchivos archivos;

    /** Recibe las dependencias desde App (inyeccion por constructor). */
    public PagoService(PagoDAO pagoDAO, PrestamoService prestamoService, GestorArchivos archivos) {
        this.pagoDAO = pagoDAO;
        this.prestamoService = prestamoService;
        this.archivos = archivos;
    }

    /**
     * Registra un abono a un prestamo y actualiza su saldo y estado.
     *
     * Por que existe: es la funcion principal del modulo de pagos.
     *
     * Como funciona:
     *   1. Busca el prestamo (si no existe, NoEncontradoException).
     *   2. Valida:
     *      - que no este "Pagado" (se puede abonar si esta Activo o en Mora),
     *      - que el abono sea mayor que 0,
     *      - que el abono no sea mayor a lo que se debe.
     *   3. Calcula el nuevo saldo (saldo actual - abono).
     *   4. Decide el nuevo estado con ese saldo:
     *      - saldo 0          -> "Pagado"
     *      - sigue atrasado   -> "Mora"
     *      - ya esta al dia   -> "Activo"
     *      Por que se recalcula: un cliente en mora que abona lo suficiente
     *      debe volver a quedar "Activo" sin que nadie lo cambie a mano.
     *   5. Guarda el pago y el nuevo saldo/estado en una sola transaccion.
     *   6. Actualiza pagos.txt y prestamos.txt (cambiaron los dos).
     *
     * @param prestamoId id del prestamo al que se abona
     * @param monto      valor del abono
     * @return el pago registrado, con su id
     * @throws CrediYaException si el prestamo no existe, el abono no es valido o falla la BD
     */
    public Pago registrarAbono(int prestamoId, double monto) throws CrediYaException {
        // 1. Buscamos el prestamo con el saldo mas reciente
        Prestamo prestamo = prestamoService.buscar(prestamoId);

        // 2. Validaciones
        if (prestamo.estaPagado()) {
            throw new DatoInvalidoException("El prestamo #" + prestamoId + " ya esta pagado");
        }
        Validador.positivo(monto, "monto del abono");
        if (monto > prestamo.getSaldoPendiente()) {
            throw new DatoInvalidoException("El abono ($" + String.format("%,.2f", monto)
                    + ") es mayor al saldo pendiente ($" + String.format("%,.2f", prestamo.getSaldoPendiente()) + ")");
        }

        // 3. Nuevo saldo (redondeado para no arrastrar decimales raros)
        double nuevoSaldo = Prestamo.redondear(prestamo.getSaldoPendiente() - monto);

        // 4. Nuevo estado. Primero se actualiza el saldo en el objeto para que
        //    estaEnMora() calcule con lo que va a quedar debiendo.
        prestamo.setSaldoPendiente(nuevoSaldo);
        String nuevoEstado;
        if (nuevoSaldo <= 0) {
            nuevoEstado = Prestamo.PAGADO;       // ya no debe nada
        } else if (prestamo.estaEnMora(LocalDate.now())) {
            nuevoEstado = Prestamo.MORA;         // sigue atrasado
        } else {
            nuevoEstado = Prestamo.ACTIVO;       // esta al dia
        }

        // 5. Guardamos el pago y actualizamos el prestamo en una sola transaccion
        Pago pago = new Pago(prestamoId, LocalDate.now(), monto);
        pagoDAO.registrarAbono(pago, nuevoSaldo, nuevoEstado);

        // 6. Actualizamos los dos archivos porque cambiaron pagos y prestamos
        exportarArchivo();
        prestamoService.exportarArchivo();
        return pago;
    }

    /**
     * Historial de pagos de un prestamo, ordenado por fecha.
     *
     * Por que existe: el enunciado pide "mostrar historico de pagos".
     *
     * Como funciona:
     *   1. Valida que el prestamo exista.
     *   2. Trae todos los pagos y con un Stream:
     *      - filter: deja solo los de ese prestamo (lambda),
     *      - sorted: los ordena por fecha (Comparator con referencia a metodo).
     *
     * @param prestamoId id del prestamo
     * @return pagos del prestamo del mas viejo al mas nuevo
     * @throws CrediYaException si el prestamo no existe o falla la BD
     */
    public List<Pago> historialPorPrestamo(int prestamoId) throws CrediYaException {
        prestamoService.buscar(prestamoId); // valida que el prestamo exista
        return pagoDAO.listar().stream()
                .filter(p -> p.getPrestamoId() == prestamoId)
                .sorted(Comparator.comparing(Pago::getFechaPago))
                .toList();
    }

    /**
     * Devuelve todos los pagos registrados.
     *
     * @return lista de pagos
     * @throws CrediYaException si falla la BD
     */
    public List<Pago> listar() throws CrediYaException {
        return pagoDAO.listar();
    }

    /**
     * Escribe todos los pagos de la BD en pagos.txt.
     * Se llama despues de cada abono para que el archivo quede igual a MySQL.
     *
     * @throws CrediYaException si falla la BD o el archivo
     */
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = pagoDAO.listar().stream()
                .map(Pago::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
