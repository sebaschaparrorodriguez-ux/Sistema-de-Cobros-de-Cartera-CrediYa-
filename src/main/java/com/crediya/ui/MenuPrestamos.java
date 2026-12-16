package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Prestamo;
import com.crediya.service.PrestamoService;

import java.util.List;

/**
 * Menu del modulo de prestamos: registrar, listar, buscar por estado,
 * ver detalle y cambiar estado.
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
        return new String[]{
                "Registrar prestamo",
                "Listar prestamos",
                "Buscar prestamos por estado (Activo / Pagado / Mora)",
                "Ver detalle de un prestamo",
                "Cambiar estado de un prestamo"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> listar();
            case 3 -> buscarPorEstado();
            case 4 -> verDetalle();
            case 5 -> cambiarEstado();
        }
    }

    // Pide los datos, registra el prestamo y muestra el calculo de intereses
    private void registrar() throws CrediYaException {
        System.out.println("=== REGISTRO DE PRÉSTAMOS ===");
        int clienteId = consola.leerEntero("ID del cliente: ");
        int empleadoId = consola.leerEntero("ID del empleado que lo otorga: ");
        double monto = consola.leerDecimal("Monto a prestar: ");
        double interes = consola.leerDecimal("Interes mensual (%): ");
        int plazo = consola.leerEntero("Plazo (meses): ");

        Prestamo p = prestamoService.crear(clienteId, empleadoId, monto, interes, plazo);
        System.out.println("Préstamo registrado correctamente.");
        System.out.println(p);
        System.out.printf("  Cuota mensual: $%,.2f (x%d) | Fecha final: %s%n",
                p.getValorCuota(), p.getPlazoMeses(), p.getFechaFin());
    }

    // Muestra todos los prestamos con su total (usa listarPrestamos del GestorPrestamos)
    private void listar() throws CrediYaException {
        System.out.println("=== LISTADO DE PRÉSTAMOS ===");
        prestamoService.imprimirPrestamos();
    }

    // Pide un estado y muestra los prestamos que lo tienen (Stream API)
    private void buscarPorEstado() throws CrediYaException {
        String estado = consola.leerTexto("Estado a buscar (Activo, Pagado o Mora): ");
        List<Prestamo> encontrados = prestamoService.buscarPorEstado(estado);

        // Mostramos el estado bien escrito en el titulo (ej: "activo" -> "Activo")
        System.out.println("=== PRÉSTAMOS EN ESTADO '" + Prestamo.normalizarEstado(estado) + "' ===");
        if (encontrados.isEmpty()) {
            System.out.println("No hay prestamos en ese estado.");
            return;
        }
        // forEach con lambda para imprimir cada prestamo
        encontrados.forEach(p -> System.out.println("Préstamo ID " + p.getId() + " - Estado: " + p.getEstado()));
        System.out.println("Total: " + encontrados.size());
    }

    // Muestra toda la informacion de un prestamo
    private void verDetalle() throws CrediYaException {
        int id = consola.leerEntero("ID del prestamo: ");
        Prestamo p = prestamoService.buscar(id);
        System.out.println(p.toStringDetallado());
        System.out.printf("  Pagado hasta hoy: $%,.2f | Fecha final: %s%n", p.getTotalPagado(), p.getFechaFin());
    }

    // Cambia el estado a Activo, Pagado o Mora
    private void cambiarEstado() throws CrediYaException {
        int id = consola.leerEntero("ID del prestamo: ");
        System.out.println("1. " + Prestamo.ACTIVO);
        System.out.println("2. " + Prestamo.PAGADO);
        System.out.println("3. " + Prestamo.MORA);
        int op = consola.leerEntero("Nuevo estado: ");
        String estado = switch (op) {
            case 1 -> Prestamo.ACTIVO;
            case 2 -> Prestamo.PAGADO;
            case 3 -> Prestamo.MORA;
            default -> null;
        };
        if (estado == null) {
            consola.error("Estado no valido");
            return;
        }
        prestamoService.cambiarEstado(id, estado);
        consola.exito("El prestamo #" + id + " ahora esta en estado " + estado);
    }
}
