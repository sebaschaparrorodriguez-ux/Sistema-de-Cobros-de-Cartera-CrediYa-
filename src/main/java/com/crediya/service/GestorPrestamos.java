package com.crediya.service;

import com.crediya.exception.DatoInvalidoException;
import com.crediya.model.Prestamo;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestion de prestamos EN MEMORIA. (ACTIVIDAD 2, puntos 2 y 4)
 *
 * POR QUE EXISTE:
 *   La Actividad 2 pide una clase GestorPrestamos que maneje una lista
 *   (ArrayList) de objetos Prestamo con tres metodos: registrarPrestamo(),
 *   listarPrestamos() y buscarPorEstado(). Trabajar con una lista en memoria
 *   permite practicar el manejo de COLECCIONES y la STREAM API.
 *
 * COMO FUNCIONA:
 *   - Tiene un ArrayList<Prestamo> privado que solo se modifica con sus metodos.
 *   - PrestamoService llena la lista con los prestamos de MySQL (cargar) antes
 *     de listar o buscar, asi la memoria siempre tiene los datos al dia.
 *   - Al registrar un prestamo nuevo, primero pasa por aqui (se valida y se
 *     agrega a la lista) y despues PrestamoService lo guarda en la BD.
 *
 * COMO SE CONECTA CON EL RESTO:
 *   MenuPrestamos -> PrestamoService -> GestorPrestamos (memoria)
 *                                    -> PrestamoDAO     (MySQL)
 */
public class GestorPrestamos {

    // Lista en memoria con los prestamos. Es final porque la lista no se
    // reemplaza nunca, solo se le agregan o quitan elementos.
    private final List<Prestamo> prestamos = new ArrayList<>();

    /**
     * Registra un prestamo en la lista despues de validarlo. (ACTIVIDAD 2)
     *
     * Por que existe: la actividad pide validar que el monto y el plazo sean
     * mayores que 0 antes de aceptar el prestamo. Un prestamo de $0 o a 0
     * meses no tiene sentido (y el plazo en 0 haria una division por cero al
     * calcular la cuota).
     *
     * Como funciona:
     *   1. Si el prestamo es null, lo rechaza.
     *   2. Si el monto es 0 o negativo, lanza DatoInvalidoException.
     *   3. Si el plazo es 0 o negativo, lanza DatoInvalidoException.
     *   4. Si paso todas las validaciones, lo agrega al ArrayList.
     *
     * @param p prestamo a registrar
     * @throws DatoInvalidoException si el prestamo es null, o si el monto o el
     *                               plazo no son mayores que 0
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
     * Muestra en consola los prestamos con su total calculado. (ACTIVIDAD 2)
     *
     * Por que existe: la actividad pide un metodo que liste los prestamos
     * mostrando el total a pagar de cada uno.
     *
     * Como funciona: recorre la lista con forEach y una referencia a metodo
     * (System.out::println). Al imprimir cada prestamo, Java llama a su
     * toString(), que ya incluye el total calculado con calcularTotalAPagar().
     * Si la lista esta vacia muestra un mensaje en vez de no mostrar nada.
     */
    public void listarPrestamos() {
        if (prestamos.isEmpty()) {
            System.out.println("No hay prestamos registrados.");
            return;
        }
        prestamos.forEach(System.out::println);
    }

    /**
     * Busca los prestamos que tengan un estado. (ACTIVIDAD 2, punto 4)
     *
     * Por que existe: la actividad pide filtrar los prestamos por estado usando
     * Stream API y expresiones lambda. Tambien lo usan los reportes para sacar
     * los prestamos activos, en mora y pagados.
     *
     * Como funciona:
     *   1. prestamos.stream()  -> convierte la lista en un flujo de datos.
     *   2. .filter(p -> ...)   -> la LAMBDA se ejecuta con cada prestamo y solo
     *                             deja pasar los que tienen el estado buscado.
     *                             Se usa equalsIgnoreCase para que "activo" y
     *                             "Activo" den lo mismo, y se revisa que el estado
     *                             no sea null para evitar un NullPointerException.
     *   3. .toList()           -> junta los que pasaron el filtro en una lista nueva.
     *   La lista original no se modifica.
     *
     * @param estado estado a buscar ("Activo", "Pagado" o "Mora")
     * @return lista con los prestamos en ese estado (vacia si no hay ninguno)
     */
    public List<Prestamo> buscarPorEstado(String estado) {
        return prestamos.stream()
                .filter(p -> p.getEstado() != null && p.getEstado().equalsIgnoreCase(estado))
                .toList();
    }

    /**
     * Devuelve una COPIA de la lista de prestamos.
     *
     * Por que una copia: si devolvieramos la lista original, cualquier clase
     * podria agregarle o borrarle prestamos sin pasar por registrarPrestamo()
     * (y sin validar). Asi se protege el encapsulamiento.
     *
     * @return copia de la lista
     */
    public List<Prestamo> getPrestamos() {
        return new ArrayList<>(prestamos);
    }

    /**
     * Reemplaza el contenido de la lista con los prestamos de la base de datos.
     *
     * Por que existe: la lista en memoria se pierde cuando se cierra el
     * programa, pero los prestamos quedan guardados en MySQL. Con este metodo
     * PrestamoService vuelve a llenar la memoria con lo que hay en la BD (que
     * tambien incluye los cambios de saldo y estado que hacen los pagos).
     *
     * Como funciona: borra lo que habia (clear) y agrega los nuevos (addAll).
     * No se validan porque ya fueron validados cuando se registraron.
     *
     * @param desdeBD prestamos leidos de la base de datos
     */
    public void cargar(List<Prestamo> desdeBD) {
        prestamos.clear();
        prestamos.addAll(desdeBD);
    }
}
