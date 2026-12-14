package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;

import java.util.List;

/**
 * Menu del modulo de pagos: registrar abonos y ver historial.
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

    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> registrarAbono();
            case 2 -> historial();
            case 3 -> imprimirLista(pagoService.listar(), "No hay pagos registrados.");
        }
    }

    // Muestra el saldo actual, pide el abono y muestra como queda
    private void registrarAbono() throws CrediYaException {
        int prestamoId = consola.leerEntero("ID del prestamo: ");
        Prestamo antes = prestamoService.buscar(prestamoId);
        System.out.printf("Saldo pendiente actual: $%,.2f | Cuota: $%,.2f%n",
                antes.getSaldoPendiente(), antes.getValorCuota());

        double monto = consola.leerDecimal("Valor del abono: ");
        Pago pago = pagoService.registrarAbono(prestamoId, monto);

        // Volvemos a consultar el prestamo para mostrar el saldo actualizado
        Prestamo despues = prestamoService.buscar(prestamoId);
        consola.exito("Pago #" + pago.getId() + " registrado.");
        System.out.printf("  Nuevo saldo: $%,.2f | Estado: %s%n", despues.getSaldoPendiente(), despues.getEstado());
    }

    // Muestra todos los pagos de un prestamo y cuanto se ha pagado
    private void historial() throws CrediYaException {
        int prestamoId = consola.leerEntero("ID del prestamo: ");
        List<Pago> pagos = pagoService.historialPorPrestamo(prestamoId);
        imprimirLista(pagos, "Este prestamo no tiene pagos.");

        // Sumamos los pagos con un Stream
        double total = pagos.stream().mapToDouble(Pago::getMonto).sum();
        System.out.printf("Total abonado: $%,.2f%n", total);
    }
}
