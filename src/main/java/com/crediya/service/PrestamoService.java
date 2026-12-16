package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.PrestamoDAO;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.model.Prestamo;

import java.time.LocalDate;
import java.util.List;

/**
 * Logica del modulo de prestamos.
 * Une las tres partes:
 *   - GestorPrestamos: la lista en memoria (validar, listar, buscar por estado).
 *   - PrestamoDAO: la base de datos (guardarPrestamoEnBD, listar, actualizar estado).
 *   - GestorArchivos: el archivo prestamos.txt.
 */
public class PrestamoService {

    private static final String ARCHIVO = "prestamos.txt";
    private static final String ENCABEZADO = "id;cliente_id;empleado_id;monto;interes_mensual;plazo_meses;fecha_inicio;estado;saldo_pendiente";

    private final PrestamoDAO prestamoDAO;
    private final GestorPrestamos gestor;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;
    private final GestorArchivos archivos;

    public PrestamoService(PrestamoDAO prestamoDAO, GestorPrestamos gestor, ClienteService clienteService,
                           EmpleadoService empleadoService, GestorArchivos archivos) {
        this.prestamoDAO = prestamoDAO;
        this.gestor = gestor;
        this.clienteService = clienteService;
        this.empleadoService = empleadoService;
        this.archivos = archivos;
    }

    /**
     * Carga en memoria (GestorPrestamos) los prestamos que hay en la BD.
     * Se llama antes de listar o buscar para tener siempre los datos al dia.
     */
    public void cargarDesdeBD() throws CrediYaException {
        gestor.cargar(prestamoDAO.listar());
    }

    /**
     * Crea un prestamo nuevo:
     *   1. Revisa que existan el cliente y el empleado.
     *   2. Lo registra en memoria (aqui se valida monto y plazo > 0).
     *   3. Lo guarda en MySQL con guardarPrestamoEnBD.
     *   4. Actualiza prestamos.txt.
     */
    public Prestamo crear(int clienteId, int empleadoId, double monto, double interesMensual, int plazoMeses)
            throws CrediYaException {
        // 1. Cliente y empleado deben existir (si no, lanzan NoEncontradoException)
        clienteService.buscar(clienteId);
        empleadoService.buscar(empleadoId);
        if (interesMensual < 0 || interesMensual > 100) {
            throw new DatoInvalidoException("El interes mensual debe estar entre 0 y 100");
        }

        Prestamo prestamo = new Prestamo(clienteId, empleadoId, monto, interesMensual, plazoMeses);

        // 2. Validacion y registro en la lista en memoria
        cargarDesdeBD();
        gestor.registrarPrestamo(prestamo);

        // 3. Persistencia en la base de datos
        prestamoDAO.guardarPrestamoEnBD(prestamo);

        // 4. Persistencia en el archivo
        exportarArchivo();
        return prestamo;
    }

    // Lista todos los prestamos (desde la memoria, recien cargada de la BD)
    public List<Prestamo> listar() throws CrediYaException {
        cargarDesdeBD();
        return gestor.getPrestamos();
    }

    // Imprime todos los prestamos con su total (metodo listarPrestamos del gestor)
    public void imprimirPrestamos() throws CrediYaException {
        cargarDesdeBD();
        gestor.listarPrestamos();
    }

    /**
     * Busca los prestamos que tengan el estado indicado ("Activo", "Pagado" o "Mora").
     * El filtrado lo hace el GestorPrestamos con Stream API.
     */
    public List<Prestamo> buscarPorEstado(String estado) throws CrediYaException {
        if (Prestamo.normalizarEstado(estado) == null) {
            throw new DatoInvalidoException("Estado no valido: '" + estado + "'. Use Activo, Pagado o Mora");
        }
        cargarDesdeBD();
        return gestor.buscarPorEstado(estado);
    }

    // Busca un prestamo por id
    public Prestamo buscar(int id) throws CrediYaException {
        return prestamoDAO.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un prestamo con id " + id));
    }

    // Prestamos de un cliente (filtrados con Stream y lambda)
    public List<Prestamo> listarPorCliente(int clienteId) throws CrediYaException {
        clienteService.buscar(clienteId);
        return listar().stream()
                .filter(p -> p.getClienteId() == clienteId)
                .toList();
    }

    /**
     * Cambia el estado de un prestamo a mano ("Activo", "Pagado" o "Mora").
     * Sirve para corregir errores; normalmente el estado cambia solo con los pagos.
     */
    public void cambiarEstado(int prestamoId, String nuevoEstado) throws CrediYaException {
        String estado = Prestamo.normalizarEstado(nuevoEstado);
        if (estado == null) {
            throw new DatoInvalidoException("Estado no valido: '" + nuevoEstado + "'. Use Activo, Pagado o Mora");
        }
        Prestamo prestamo = buscar(prestamoId);
        if (prestamo.getEstado().equals(estado)) {
            throw new DatoInvalidoException("El prestamo ya esta en estado " + estado);
        }
        // Si ya no debe nada no puede volver a Activo ni a Mora
        if (!estado.equals(Prestamo.PAGADO) && prestamo.getSaldoPendiente() <= 0) {
            throw new DatoInvalidoException("El prestamo no tiene saldo pendiente, solo puede estar Pagado");
        }
        prestamoDAO.actualizarEstado(prestamoId, estado);
        exportarArchivo();
    }

    /**
     * Revisa todos los prestamos que no estan pagados y les pone
     * "Mora" si el cliente esta atrasado o "Activo" si esta al dia.
     * Se ejecuta al iniciar el programa para que los estados esten al dia.
     * Devuelve cuantos prestamos cambiaron de estado.
     */
    public int actualizarEstadosMora() throws CrediYaException {
        LocalDate hoy = LocalDate.now();
        int cambios = 0;
        for (Prestamo p : listar()) {
            if (p.estaPagado()) {
                continue;
            }
            String estadoCorrecto = p.estaEnMora(hoy) ? Prestamo.MORA : Prestamo.ACTIVO;
            if (!estadoCorrecto.equals(p.getEstado())) {
                prestamoDAO.actualizarEstado(p.getId(), estadoCorrecto);
                cambios++;
            }
        }
        if (cambios > 0) {
            exportarArchivo();
        }
        return cambios;
    }

    // Escribe todos los prestamos en prestamos.txt
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = prestamoDAO.listar().stream()
                .map(Prestamo::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
