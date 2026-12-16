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
 *
 * POR QUE EXISTE:
 *   El enunciado pide consultar prestamos activos, vencidos, clientes morosos,
 *   etc., usando expresiones LAMBDA y STREAM API. Todos esos calculos estan
 *   aqui para que el menu solo tenga que mostrarlos.
 *
 * COMO FUNCIONA:
 *   Cada reporte toma la lista de prestamos (o clientes) y la procesa con un
 *   Stream: filter para quedarse con algunos, map para transformarlos,
 *   sorted para ordenarlos, y Collectors para agruparlos o sumarlos.
 *   Esta clase NO modifica datos, solo consulta.
 */
public class ReporteService {

    private final PrestamoService prestamoService;
    private final ClienteService clienteService;

    /** Recibe los servicios que necesita desde App (inyeccion por constructor). */
    public ReporteService(PrestamoService prestamoService, ClienteService clienteService) {
        this.prestamoService = prestamoService;
        this.clienteService = clienteService;
    }

    /**
     * Metodo general para filtrar prestamos con cualquier condicion.
     *
     * Por que existe: varios reportes hacen lo mismo (recorrer los prestamos y
     * quedarse con los que cumplen algo). En vez de repetir el stream en cada
     * uno, este metodo recibe la condicion como parametro.
     *
     * Como funciona: recibe un Predicate, que es una lambda que recibe un
     * prestamo y devuelve true o false. Ej: p -> !p.estaPagado()
     *
     * @param condicion lambda que decide que prestamos se quedan
     * @return prestamos que cumplen la condicion
     */
    private List<Prestamo> filtrarPrestamos(Predicate<Prestamo> condicion) throws CrediYaException {
        return prestamoService.listar().stream()
                .filter(condicion)
                .toList();
    }

    /**
     * Prestamos activos: estado "Activo" (el cliente va al dia).
     * Usa buscarPorEstado() del GestorPrestamos (Stream + lambda).
     */
    public List<Prestamo> prestamosActivos() throws CrediYaException {
        return prestamoService.buscarPorEstado(Prestamo.ACTIVO);
    }

    /**
     * Prestamos en mora: estado "Mora" (el cliente esta atrasado).
     * Usa buscarPorEstado() del GestorPrestamos.
     */
    public List<Prestamo> prestamosEnMora() throws CrediYaException {
        return prestamoService.buscarPorEstado(Prestamo.MORA);
    }

    /**
     * Prestamos pagados: estado "Pagado".
     * Usa buscarPorEstado() del GestorPrestamos.
     */
    public List<Prestamo> prestamosPagados() throws CrediYaException {
        return prestamoService.buscarPorEstado(Prestamo.PAGADO);
    }

    /**
     * Prestamos por cobrar: los que NO estan pagados (Activo + Mora).
     *
     * Por que existe: para calcular la deuda total y la cartera pendiente hay
     * que sumar tanto los activos como los que estan en mora.
     */
    public List<Prestamo> prestamosPorCobrar() throws CrediYaException {
        return filtrarPrestamos(p -> !p.estaPagado());
    }

    /**
     * Prestamos vencidos: ya paso la fecha final y no se han terminado de pagar.
     * La fecha de hoy se calcula una sola vez y la lambda la usa con cada prestamo.
     */
    public List<Prestamo> prestamosVencidos() throws CrediYaException {
        LocalDate hoy = LocalDate.now();
        return filtrarPrestamos(p -> p.estaVencido(hoy));
    }

    /**
     * Clientes morosos: clientes que tienen al menos un prestamo en "Mora".
     *
     * Como funciona:
     *   1. De los prestamos en mora saca el id del cliente (map) y los junta
     *      en un Set. Por que Set: si un cliente tiene dos prestamos en mora,
     *      el Set no lo repite.
     *   2. Recorre los clientes y deja solo los que estan en ese Set.
     *
     * @return lista de clientes morosos
     */
    public List<Cliente> clientesMorosos() throws CrediYaException {
        Set<Integer> idsMorosos = prestamosEnMora().stream()
                .map(Prestamo::getClienteId)
                .collect(Collectors.toSet());

        return clienteService.listar().stream()
                .filter(c -> idsMorosos.contains(c.getId()))
                .toList();
    }

    /**
     * Deuda total de cada cliente (suma de los saldos de sus prestamos por cobrar).
     *
     * Como funciona: Collectors.groupingBy agrupa los prestamos por cliente y
     * Collectors.summingDouble suma el saldo de cada grupo.
     * Resultado: un Map donde la llave es el id del cliente y el valor lo que debe.
     *
     * @return mapa id del cliente -> deuda total
     */
    public Map<Integer, Double> deudaPorCliente() throws CrediYaException {
        return prestamosPorCobrar().stream()
                .collect(Collectors.groupingBy(Prestamo::getClienteId,
                        Collectors.summingDouble(Prestamo::getSaldoPendiente)));
    }

    /**
     * Cantidad de prestamos que ha otorgado cada empleado.
     *
     * Como funciona: groupingBy agrupa por empleado y Collectors.counting()
     * cuenta cuantos prestamos quedaron en cada grupo.
     *
     * @return mapa id del empleado -> cantidad de prestamos
     */
    public Map<Integer, Long> prestamosPorEmpleado() throws CrediYaException {
        return prestamoService.listar().stream()
                .collect(Collectors.groupingBy(Prestamo::getEmpleadoId, Collectors.counting()));
    }

    /**
     * Total de plata que le deben a CrediYa (suma de los saldos pendientes).
     * mapToDouble convierte cada prestamo en su saldo y sum() los suma.
     */
    public double carteraPendiente() throws CrediYaException {
        return prestamosPorCobrar().stream()
                .mapToDouble(Prestamo::getSaldoPendiente)
                .sum();
    }

    /**
     * Total de plata que se ha prestado (suma de los montos de los prestamos).
     */
    public double totalPrestado() throws CrediYaException {
        return prestamoService.listar().stream()
                .mapToDouble(Prestamo::getMonto)
                .sum();
    }

    /**
     * Los prestamos con mayor saldo pendiente.
     *
     * Como funciona: ordena los prestamos por cobrar de mayor a menor saldo
     * (comparingDouble + reversed) y se queda con los primeros (limit).
     *
     * @param cantidad cuantos prestamos mostrar
     * @return los prestamos con las deudas mas grandes
     */
    public List<Prestamo> topDeudas(int cantidad) throws CrediYaException {
        return prestamosPorCobrar().stream()
                .sorted(Comparator.comparingDouble(Prestamo::getSaldoPendiente).reversed())
                .limit(cantidad)
                .toList();
    }
}
