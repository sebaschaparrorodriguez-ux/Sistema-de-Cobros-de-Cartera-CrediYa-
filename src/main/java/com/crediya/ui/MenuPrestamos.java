package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Prestamo;
import com.crediya.service.PrestamoService;

import java.util.List;

/**
 * Menu del modulo de prestamos.
 *
 * POR QUE EXISTE:
 *   Es la pantalla donde se prueba la Actividad 2: registrar prestamos,
 *   listarlos con su total y buscarlos por estado. Los encabezados
 *   ("=== REGISTRO DE PRÉSTAMOS ===", etc.) son los mismos del ejemplo de
 *   ejecucion de la actividad.
 *
 * COMO FUNCIONA:
 *   Pide datos y muestra resultados. Toda la logica esta en PrestamoService,
 *   que a su vez usa GestorPrestamos (memoria) y PrestamoDAO (MySQL).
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

    /** Llama al metodo que corresponde a cada opcion. */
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

    /**
     * Pide los datos y registra el prestamo. (ACTIVIDAD 2: registro)
     *
     * Como funciona: lee los datos, llama a PrestamoService.crear() (que valida
     * con registrarPrestamo y guarda con guardarPrestamoEnBD) y muestra el
     * prestamo con su total calculado, la cuota y la fecha final.
     * Si el monto o el plazo no son mayores que 0, llega una
     * DatoInvalidoException y MenuBase muestra el mensaje.
     */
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

    /**
     * Muestra todos los prestamos con su total. (ACTIVIDAD 2: listarPrestamos)
     * Por dentro termina llamando a GestorPrestamos.listarPrestamos().
     */
    private void listar() throws CrediYaException {
        System.out.println("=== LISTADO DE PRÉSTAMOS ===");
        prestamoService.imprimirPrestamos();
    }

    /**
     * Pide un estado y muestra los prestamos que lo tienen. (ACTIVIDAD 2: buscarPorEstado)
     *
     * Como funciona:
     *   1. Lee el estado (no importan las mayusculas).
     *   2. PrestamoService lo valida y GestorPrestamos filtra con Stream + lambda.
     *   3. El titulo muestra el estado bien escrito (ej: "activo" -> "Activo").
     *   4. Cada prestamo se imprime con forEach y una lambda, con el formato del
     *      ejemplo de la actividad: "Préstamo ID 1 - Estado: Activo".
     */
    private void buscarPorEstado() throws CrediYaException {
        String estado = consola.leerTexto("Estado a buscar (Activo, Pagado o Mora): ");
        List<Prestamo> encontrados = prestamoService.buscarPorEstado(estado);

        System.out.println("=== PRÉSTAMOS EN ESTADO '" + Prestamo.normalizarEstado(estado) + "' ===");
        if (encontrados.isEmpty()) {
            System.out.println("No hay prestamos en ese estado.");
            return;
        }
        encontrados.forEach(p -> System.out.println("Préstamo ID " + p.getId() + " - Estado: " + p.getEstado()));
        System.out.println("Total: " + encontrados.size());
    }

    /**
     * Muestra toda la informacion de un prestamo (empleado, cuota, saldo, estado...).
     * Por que existe: el listado solo muestra lo basico, aqui se ve el detalle completo.
     */
    private void verDetalle() throws CrediYaException {
        int id = consola.leerEntero("ID del prestamo: ");
        Prestamo p = prestamoService.buscar(id);
        System.out.println(p.toStringDetallado());
        System.out.printf("  Pagado hasta hoy: $%,.2f | Fecha final: %s%n", p.getTotalPagado(), p.getFechaFin());
    }

    /**
     * Cambia el estado de un prestamo a Activo, Pagado o Mora.
     *
     * Como funciona: muestra los tres estados numerados, convierte el numero
     * escogido en el estado con un switch y le pide a PrestamoService que haga
     * el cambio (el servicio revisa si el cambio se permite).
     */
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
            default -> null; // numero que no corresponde a ningun estado
        };
        if (estado == null) {
            consola.error("Estado no valido");
            return;
        }
        prestamoService.cambiarEstado(id, estado);
        consola.exito("El prestamo #" + id + " ahora esta en estado " + estado);
    }
}
