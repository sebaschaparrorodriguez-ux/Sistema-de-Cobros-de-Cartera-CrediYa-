package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;

import java.util.List;

/**
 * Menu del modulo de pagos: registrar abonos y ver el historial.
 *
 * POR QUE EXISTE:
 *   Es la pantalla del modulo de pagos que pide el enunciado.
 *
 * COMO FUNCIONA:
 *   Pide los datos y muestra resultados. Las reglas del abono (validaciones,
 *   nuevo saldo y nuevo estado) estan en PagoService.
 */
public class MenuPagos extends MenuBase {

    private final PagoService pagoService;
    private final PrestamoService prestamoService;

    public MenuPagos(Consola consola, PagoService pagoService, PrestamoService prestamoService) {
        super(consola);
        this.pagoService = pagoService;
        this.prestamoService = prestamoService;
    }

    @Override
    protected String getTitulo() {
        return "MODULO DE PAGOS";
    }

    @Override
    protected String[] getOpciones() {
        return new String[]{"Registrar abono", "Historial de pagos de un prestamo", "Listar todos los pagos"};
    }

    /** Llama al metodo que corresponde a cada opcion. */
    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> registrarAbono();
            case 2 -> historial();
            case 3 -> imprimirLista(pagoService.listar(), "No hay pagos registrados.");
        }
    }

    /**
     * Registra un abono mostrando antes y despues el saldo del prestamo.
     *
     * Como funciona:
     *   1. Busca el prestamo y muestra cuanto debe y el valor de la cuota.
     *      Por que: para que quien registra el pago sepa cuanto cobrar.
     *   2. Pide el valor del abono y lo registra.
     *   3. Vuelve a consultar el prestamo para mostrar el saldo y el estado
     *      actualizados (pueden haber cambiado a Activo, Mora o Pagado).
     */
    private void registrarAbono() throws CrediYaException {
        int prestamoId = consola.leerEntero("ID del prestamo: ");
        Prestamo antes = prestamoService.buscar(prestamoId);
        System.out.printf("Saldo pendiente actual: $%,.2f | Cuota: $%,.2f%n",
                antes.getSaldoPendiente(), antes.getValorCuota());

        double monto = consola.leerDecimal("Valor del abono: ");
        Pago pago = pagoService.registrarAbono(prestamoId, monto);

        Prestamo despues = prestamoService.buscar(prestamoId);
        consola.exito("Pago #" + pago.getId() + " registrado.");
        System.out.printf("  Nuevo saldo: $%,.2f | Estado: %s%n", despues.getSaldoPendiente(), despues.getEstado());
    }

    /**
     * Muestra los pagos de un prestamo y cuanto se ha abonado en total.
     * La suma se hace con un Stream: mapToDouble saca el monto de cada pago y sum() los suma.
     */
    private void historial() throws CrediYaException {
        int prestamoId = consola.leerEntero("ID del prestamo: ");
        List<Pago> pagos = pagoService.historialPorPrestamo(prestamoId);
        imprimirLista(pagos, "Este prestamo no tiene pagos.");

        double total = pagos.stream().mapToDouble(Pago::getMonto).sum();
        System.out.printf("Total abonado: $%,.2f%n", total);
    }
}
