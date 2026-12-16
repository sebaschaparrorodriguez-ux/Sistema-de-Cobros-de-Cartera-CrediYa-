package com.crediya.ui;

import com.crediya.archivo.GestorArchivos;
import com.crediya.exception.CrediYaException;
import com.crediya.model.Cliente;
import com.crediya.model.Prestamo;
import com.crediya.service.ClienteService;
import com.crediya.service.EmpleadoService;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;
import com.crediya.service.ReporteService;

import java.util.List;
import java.util.Map;

/**
 * Menu del modulo de reportes.
 *
 * POR QUE EXISTE:
 *   Es la pantalla para consultar la informacion de la cartera (prestamos
 *   activos, vencidos, en mora, clientes morosos, resumen...) y para
 *   generar o revisar los archivos .txt.
 *
 * COMO FUNCIONA:
 *   Los calculos estan en ReporteService (con lambdas y streams); este menu
 *   solo los pide y les da formato para mostrarlos.
 */
public class MenuReportes extends MenuBase {

    private final ReporteService reporteService;
    private final EmpleadoService empleadoService;
    private final ClienteService clienteService;
    private final PrestamoService prestamoService;
    private final PagoService pagoService;
    private final GestorArchivos archivos;

    /**
     * Recibe varios servicios porque ademas de los reportes, este menu puede
     * exportar los cuatro archivos .txt y mostrar nombres de empleados.
     */
    public MenuReportes(Consola consola, ReporteService reporteService, EmpleadoService empleadoService,
                        ClienteService clienteService, PrestamoService prestamoService,
                        PagoService pagoService, GestorArchivos archivos) {
        super(consola);
        this.reporteService = reporteService;
        this.empleadoService = empleadoService;
        this.clienteService = clienteService;
        this.prestamoService = prestamoService;
        this.pagoService = pagoService;
        this.archivos = archivos;
    }

    @Override
    protected String getTitulo() {
        return "MODULO DE REPORTES";
    }

    @Override
    protected String[] getOpciones() {
        return new String[]{
                "Prestamos activos (al dia)",
                "Prestamos vencidos",
                "Clientes morosos",
                "Prestamos pagados",
                "Prestamos en mora",
                "Resumen general de cartera",
                "Prestamos otorgados por empleado",
                "Top 3 prestamos con mayor deuda",
                "Exportar todo a archivos .txt",
                "Ver un archivo .txt"
        };
    }

    /** Llama al reporte que corresponde a cada opcion. */
    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> imprimirPrestamos(reporteService.prestamosActivos(), "No hay prestamos activos.");
            case 2 -> imprimirPrestamos(reporteService.prestamosVencidos(), "No hay prestamos vencidos.");
            case 3 -> clientesMorosos();
            case 4 -> imprimirPrestamos(reporteService.prestamosPagados(), "No hay prestamos pagados.");
            case 5 -> imprimirPrestamos(reporteService.prestamosEnMora(), "No hay prestamos en mora.");
            case 6 -> resumen();
            case 7 -> prestamosPorEmpleado();
            case 8 -> imprimirPrestamos(reporteService.topDeudas(3), "No hay prestamos por cobrar.");
            case 9 -> exportarTodo();
            case 10 -> verArchivo();
        }
    }

    /**
     * Imprime prestamos con sus datos completos (saldo, estado, etc.).
     *
     * Por que no se usa imprimirLista(): esa usa toString(), que solo muestra
     * lo basico del ejemplo de la actividad. En los reportes se necesita ver
     * el saldo y el estado, asi que se usa toStringDetallado().
     */
    private void imprimirPrestamos(List<Prestamo> prestamos, String mensajeVacio) {
        if (prestamos.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        prestamos.forEach(p -> System.out.println(p.toStringDetallado()));
        System.out.println("Total: " + prestamos.size());
    }

    /**
     * Muestra los clientes morosos y lo que debe cada uno.
     *
     * Como funciona: pide la lista de morosos y el mapa de deudas por cliente,
     * y con forEach + lambda imprime cada cliente con su deuda
     * (getOrDefault devuelve 0 si el cliente no esta en el mapa).
     */
    private void clientesMorosos() throws CrediYaException {
        List<Cliente> morosos = reporteService.clientesMorosos();
        Map<Integer, Double> deudas = reporteService.deudaPorCliente();

        if (morosos.isEmpty()) {
            System.out.println("No hay clientes morosos. ¡Todos estan al dia!");
            return;
        }
        morosos.forEach(c -> System.out.printf("%s%n   -> Deuda total: $%,.2f%n",
                c, deudas.getOrDefault(c.getId(), 0.0)));
        System.out.println("Total morosos: " + morosos.size());
    }

    /** Muestra los numeros generales de la empresa en un solo lugar. */
    private void resumen() throws CrediYaException {
        System.out.printf("Total prestado          : $%,.2f%n", reporteService.totalPrestado());
        System.out.printf("Cartera pendiente       : $%,.2f%n", reporteService.carteraPendiente());
        System.out.println("Prestamos activos       : " + reporteService.prestamosActivos().size());
        System.out.println("Prestamos en mora       : " + reporteService.prestamosEnMora().size());
        System.out.println("Prestamos pagados       : " + reporteService.prestamosPagados().size());
        System.out.println("Prestamos vencidos      : " + reporteService.prestamosVencidos().size());
        System.out.println("Clientes morosos        : " + reporteService.clientesMorosos().size());
    }

    /**
     * Muestra cuantos prestamos ha dado cada empleado.
     * Se recorren los empleados (y no el mapa) para mostrar tambien los que tienen 0.
     */
    private void prestamosPorEmpleado() throws CrediYaException {
        Map<Integer, Long> conteo = reporteService.prestamosPorEmpleado();
        empleadoService.listar().forEach(e -> System.out.println(
                e.getNombre() + " (" + e.getRol() + "): " + conteo.getOrDefault(e.getId(), 0L) + " prestamo(s)"));
    }

    /**
     * Vuelve a escribir los 4 archivos con lo que hay en la base de datos.
     * Por que existe: por si alguien borra un .txt o cambia datos desde Workbench,
     * asi se pueden regenerar en cualquier momento.
     */
    private void exportarTodo() throws CrediYaException {
        empleadoService.exportarArchivo();
        clienteService.exportarArchivo();
        prestamoService.exportarArchivo();
        pagoService.exportarArchivo();
        consola.exito("Archivos generados en la carpeta 'datos': empleados.txt, clientes.txt, prestamos.txt y pagos.txt");
    }

    /**
     * Lee y muestra el contenido de uno de los archivos .txt.
     * Por que existe: para comprobar desde el programa que la persistencia en
     * archivos funciona (lectura de archivos con GestorArchivos.leer()).
     */
    private void verArchivo() throws CrediYaException {
        String[] nombres = {"empleados.txt", "clientes.txt", "prestamos.txt", "pagos.txt"};
        for (int i = 0; i < nombres.length; i++) {
            System.out.println("  " + (i + 1) + ". " + nombres[i]);
        }
        int op = consola.leerEntero("Archivo: ");
        if (op < 1 || op > nombres.length) {
            consola.error("Opcion no valida");
            return;
        }
        List<String> lineas = archivos.leer(nombres[op - 1]);
        imprimirLista(lineas, "El archivo esta vacio o no se ha generado todavia.");
    }
}
