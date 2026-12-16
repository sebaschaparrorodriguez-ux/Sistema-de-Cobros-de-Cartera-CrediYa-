package com.crediya.service;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Cliente;
import com.crediya.model.Prestamo;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Modulo de reportes.
 * Aqui usamos mucho las expresiones LAMBDA y la STREAM API
 * para filtrar, ordenar, agrupar y sumar los datos.
 */
public class ReporteService {

    private final PrestamoService prestamoService;
    private final ClienteService clienteService;

    public ReporteService(PrestamoService prestamoService, ClienteService clienteService) {
        this.prestamoService = prestamoService;
        this.clienteService = clienteService;
    }

    /**
     * Metodo general para filtrar prestamos con cualquier condicion.
     * Recibe un Predicate (una lambda que devuelve true o false),
     * asi los demas reportes solo tienen que pasar su condicion.
     */
    private List<Prestamo> filtrarPrestamos(Predicate<Prestamo> condicion) throws CrediYaException {
        return prestamoService.listar().stream()
                .filter(condicion)
                .toList();
    }

    // Prestamos activos = estado "Activo" (el cliente va al dia)
    public List<Prestamo> prestamosActivos() throws CrediYaException {
        return prestamoService.buscarPorEstado(Prestamo.ACTIVO);
    }

    // Prestamos en mora = estado "Mora" (el cliente esta atrasado)
    public List<Prestamo> prestamosEnMora() throws CrediYaException {
        return prestamoService.buscarPorEstado(Prestamo.MORA);
    }

    // Prestamos pagados = estado "Pagado"
    public List<Prestamo> prestamosPagados() throws CrediYaException {
        return prestamoService.buscarPorEstado(Prestamo.PAGADO);
    }

    // Prestamos por cobrar = todos los que no estan pagados (Activo + Mora)
    public List<Prestamo> prestamosPorCobrar() throws CrediYaException {
        return filtrarPrestamos(p -> !p.estaPagado());
    }

    // Prestamos vencidos = ya paso la fecha final y no se han pagado
    public List<Prestamo> prestamosVencidos() throws CrediYaException {
        LocalDate hoy = LocalDate.now();
        return filtrarPrestamos(p -> p.estaVencido(hoy));
    }

    /**
     * Clientes morosos = clientes que tienen al menos un prestamo en estado "Mora".
     */
    public List<Cliente> clientesMorosos() throws CrediYaException {
        // Sacamos los ids de los clientes con prestamos en mora (Set para no repetir)
        Set<Integer> idsMorosos = prestamosEnMora().stream()
                .map(Prestamo::getClienteId)
                .collect(Collectors.toSet());

        // Nos quedamos solo con esos clientes
        return clienteService.listar().stream()
                .filter(c -> idsMorosos.contains(c.getId()))
                .toList();
    }

    /**
     * Deuda total de cada cliente (suma de los saldos pendientes).
     * Devuelve un Map: id del cliente -> lo que debe.
     */
    public Map<Integer, Double> deudaPorCliente() throws CrediYaException {
        return prestamosPorCobrar().stream()
                .collect(Collectors.groupingBy(Prestamo::getClienteId,
                        Collectors.summingDouble(Prestamo::getSaldoPendiente)));
    }

    /**
     * Cantidad de prestamos que ha otorgado cada empleado.
     */
    public Map<Integer, Long> prestamosPorEmpleado() throws CrediYaException {
        return prestamoService.listar().stream()
                .collect(Collectors.groupingBy(Prestamo::getEmpleadoId, Collectors.counting()));
    }

    // Total de plata que le deben a CrediYa (suma de todos los saldos pendientes)
    public double carteraPendiente() throws CrediYaException {
        return prestamosPorCobrar().stream()
                .mapToDouble(Prestamo::getSaldoPendiente)
                .sum();
    }

    // Total de plata que se ha prestado
    public double totalPrestado() throws CrediYaException {
        return prestamoService.listar().stream()
                .mapToDouble(Prestamo::getMonto)
                .sum();
    }

    // Los N prestamos con mayor saldo pendiente
    public List<Prestamo> topDeudas(int cantidad) throws CrediYaException {
        return prestamosPorCobrar().stream()
                .sorted(Comparator.comparingDouble(Prestamo::getSaldoPendiente).reversed())
                .limit(cantidad)
                .toList();
    }
}
