package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.service.PrestamoService;

/**
 * Menu del modulo de prestamos: crear, listar, buscar y cambiar estado.
 */
public class MenuPrestamos extends MenuBase {

    private final PrestamoService prestamoService;

    public MenuPrestamos(Consola consola, PrestamoService prestamoService) {
        super(consola);
        this.prestamoService = prestamoService;
    }

    @Override
    protected String getTitulo() {
        return "MODULO DE PRESTAMOS";
    }

    @Override
    protected String[] getOpciones() {
        return new String[]{"Crear prestamo", "Listar prestamos", "Buscar prestamo por ID", "Cambiar estado de un prestamo"};
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> crear();
            case 2 -> imprimirLista(prestamoService.listar(), "No hay prestamos registrados.");
            case 3 -> buscar();
            case 4 -> cambiarEstado();
        }
    }

    // Pide los datos, crea el prestamo y muestra el calculo de intereses
    private void crear() throws CrediYaException {
        int clienteId = consola.leerEntero("ID del cliente: ");
        int empleadoId = consola.leerEntero("ID del empleado que lo otorga: ");
        double monto = consola.leerDecimal("Monto a prestar: ");
        double interes = consola.leerDecimal("Interes mensual (%): ");
        int cuotas = consola.leerEntero("Numero de cuotas (meses): ");

        Prestamo p = prestamoService.crear(clienteId, empleadoId, monto, interes, cuotas);
        consola.exito("Prestamo creado con ID " + p.getId());
        System.out.printf("  Monto prestado : $%,.2f%n", p.getMonto());
        System.out.printf("  Total a pagar  : $%,.2f%n", p.getMontoTotal());
        System.out.printf("  Cuota mensual  : $%,.2f (x%d)%n", p.getValorCuota(), p.getCuotas());
        System.out.println("  Fecha final    : " + p.getFechaFin());
    }

    private void buscar() throws CrediYaException {
        int id = consola.leerEntero("ID del prestamo: ");
        Prestamo p = prestamoService.buscar(id);
        System.out.println(p);
        System.out.printf("  Pagado hasta hoy: $%,.2f | Fecha final: %s%n", p.getTotalPagado(), p.getFechaFin());
    }

    // Cambia el estado entre PENDIENTE y PAGADO
    private void cambiarEstado() throws CrediYaException {
        int id = consola.leerEntero("ID del prestamo: ");
        System.out.println("1. PENDIENTE");
        System.out.println("2. PAGADO");
        int op = consola.leerEntero("Nuevo estado: ");
        if (op != 1 && op != 2) {
            consola.error("Estado no valido");
            return;
        }
        EstadoPrestamo estado = (op == 1) ? EstadoPrestamo.PENDIENTE : EstadoPrestamo.PAGADO;
        prestamoService.cambiarEstado(id, estado);
        consola.exito("El prestamo #" + id + " ahora esta " + estado);
    }
}
