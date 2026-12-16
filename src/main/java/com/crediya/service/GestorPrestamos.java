package com.crediya.service;

import com.crediya.exception.DatoInvalidoException;
import com.crediya.model.Prestamo;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestion de prestamos EN MEMORIA.
 * Maneja una lista (ArrayList) de objetos Prestamo.
 *
 * PrestamoService la llena con los prestamos de la base de datos
 * y la usa para registrar, listar y buscar por estado.
 */
public class GestorPrestamos {

    // Lista en memoria con todos los prestamos
    private final List<Prestamo> prestamos = new ArrayList<>();

    /**
     * Registra un prestamo en la lista.
     * Valida que el monto y el plazo sean mayores que 0;
     * si no, lanza la excepcion personalizada DatoInvalidoException.
     */
    public void registrarPrestamo(Prestamo p) throws DatoInvalidoException {
        if (p == null) {
            throw new DatoInvalidoException("El prestamo no puede ser nulo");
        }
        if (p.getMonto() <= 0) {
            throw new DatoInvalidoException("El monto debe ser mayor que 0 (se escribio " + p.getMonto() + ")");
        }
        if (p.getPlazoMeses() <= 0) {
            throw new DatoInvalidoException("El plazo debe ser mayor que 0 (se escribio " + p.getPlazoMeses() + ")");
        }
        prestamos.add(p);
    }

    /**
     * Muestra en consola todos los prestamos con su total calculado.
     * Cada prestamo se imprime con su toString(), que ya incluye el total.
     */
    public void listarPrestamos() {
        if (prestamos.isEmpty()) {
            System.out.println("No hay prestamos registrados.");
            return;
        }
        prestamos.forEach(System.out::println);
    }

    /**
     * Busca los prestamos cuyo estado coincida con el parametro.
     * Usa Stream API con una expresion lambda en el filter.
     * No importa si se escribe "activo" o "Activo".
     */
    public List<Prestamo> buscarPorEstado(String estado) {
        return prestamos.stream()
                .filter(p -> p.getEstado() != null && p.getEstado().equalsIgnoreCase(estado))
                .toList();
    }

    // Devuelve una copia de la lista (asi nadie la modifica desde afuera)
    public List<Prestamo> getPrestamos() {
        return new ArrayList<>(prestamos);
    }

    // Borra la lista y la vuelve a llenar (se usa al cargar los prestamos desde la BD)
    public void cargar(List<Prestamo> desdeBD) {
        prestamos.clear();
        prestamos.addAll(desdeBD);
    }
}
