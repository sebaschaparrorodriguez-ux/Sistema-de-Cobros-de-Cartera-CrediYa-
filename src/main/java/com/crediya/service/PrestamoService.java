package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.PrestamoDAO;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.exception.ValidacionException;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.util.Validador;

import java.time.LocalDate;
import java.util.List;

/**
 * Logica del modulo de prestamos.
 * Crea prestamos asociando un cliente y un empleado, calcula el total
 * con intereses y la cuota mensual, y permite cambiar el estado.
 */
public class PrestamoService {

    private static final String ARCHIVO = "prestamos.txt";
    private static final String ENCABEZADO = "id;cliente_id;empleado_id;monto;interes;cuotas;fecha_inicio;estado;saldo_pendiente";

    private final PrestamoDAO prestamoDAO;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;
    private final GestorArchivos archivos;

    public PrestamoService(PrestamoDAO prestamoDAO, ClienteService clienteService,
                           EmpleadoService empleadoService, GestorArchivos archivos) {
        this.prestamoDAO = prestamoDAO;
        this.clienteService = clienteService;
        this.empleadoService = empleadoService;
        this.archivos = archivos;
    }

    /**
     * Crea un prestamo nuevo.
     * El monto total y la cuota se calculan solos dentro de la clase Prestamo.
     */
    public Prestamo crear(int clienteId, int empleadoId, double monto, double interes, int cuotas)
            throws CrediYaException {
        // Revisamos que el cliente y el empleado existan (si no, lanzan NoEncontradoException)
        clienteService.buscar(clienteId);
        empleadoService.buscar(empleadoId);

        // Validamos los valores del prestamo
        Validador.positivo(monto, "monto");
        Validador.positivo(cuotas, "cuotas");
        if (interes < 0 || interes > 100) {
            throw new ValidacionException("El interes debe estar entre 0 y 100");
        }

        // Creamos el prestamo con la fecha de hoy y lo guardamos
        Prestamo prestamo = new Prestamo(clienteId, empleadoId, monto, interes, cuotas, LocalDate.now());
        prestamoDAO.guardar(prestamo);
        exportarArchivo();
        return prestamo;
    }

    // Lista todos los prestamos
    public List<Prestamo> listar() throws CrediYaException {
        return prestamoDAO.listar();
    }

    // Busca un prestamo por id
    public Prestamo buscar(int id) throws CrediYaException {
        return prestamoDAO.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un prestamo con id " + id));
    }

    /**
     * Devuelve los prestamos de un cliente.
     * Filtramos la lista con un Stream y una expresion lambda.
     */
    public List<Prestamo> listarPorCliente(int clienteId) throws CrediYaException {
        clienteService.buscar(clienteId); // valida que el cliente exista
        return prestamoDAO.listar().stream()
                .filter(p -> p.getClienteId() == clienteId)
                .toList();
    }

    /**
     * Cambia el estado de un prestamo a PENDIENTE o PAGADO.
     * Normalmente el estado cambia solo cuando se paga todo,
     * pero esta opcion sirve para corregir errores a mano.
     */
    public void cambiarEstado(int prestamoId, EstadoPrestamo nuevoEstado) throws CrediYaException {
        Prestamo prestamo = buscar(prestamoId);
        if (prestamo.getEstado() == nuevoEstado) {
            throw new ValidacionException("El prestamo ya esta en estado " + nuevoEstado);
        }
        // Un prestamo que ya no debe nada no puede volver a quedar pendiente
        if (nuevoEstado == EstadoPrestamo.PENDIENTE && prestamo.getSaldoPendiente() <= 0) {
            throw new ValidacionException("El prestamo no tiene saldo pendiente, no puede volver a PENDIENTE");
        }
        prestamoDAO.actualizarEstado(prestamoId, nuevoEstado);
        exportarArchivo();
    }

    // Escribe todos los prestamos en prestamos.txt
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = prestamoDAO.listar().stream()
                .map(Prestamo::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
