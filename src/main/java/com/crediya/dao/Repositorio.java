package com.crediya.dao;

import com.crediya.exception.CrediYaException;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz generica para los DAO (patron DAO = Data Access Object).
 *
 * POR QUE EXISTE:
 *   Los cuatro DAO (empleados, clientes, prestamos y pagos) hacen las mismas
 *   tres operaciones basicas: guardar, listar y buscar por id. Esta interfaz
 *   define ese "contrato" una sola vez.
 *   Ademas, los servicios dependen de esta interfaz y no de MySQL directamente
 *   (principio de Inversion de Dependencias de SOLID): si mañana los datos
 *   vinieran de otro lado, solo se cambia la clase DAO.
 *
 * COMO FUNCIONA:
 *   La <T> es un tipo generico: cuando una clase dice
 *   "implements Repositorio<Cliente>", T pasa a ser Cliente y los metodos
 *   quedan como guardar(Cliente), List<Cliente> listar(), etc.
 *
 * @param <T> tipo de objeto que maneja el DAO (Empleado, Cliente, Prestamo o Pago)
 */
public interface Repositorio<T> {

    /**
     * Guarda el objeto en la base de datos.
     *
     * @param objeto objeto a guardar
     * @return el id que le asigno MySQL
     * @throws CrediYaException si falla la base de datos
     */
    int guardar(T objeto) throws CrediYaException;

    /**
     * Trae todos los registros de la tabla.
     *
     * @return lista con todos los objetos (vacia si no hay ninguno)
     * @throws CrediYaException si falla la base de datos
     */
    List<T> listar() throws CrediYaException;

    /**
     * Busca un registro por su id.
     *
     * Por que Optional: el registro puede no existir. En vez de devolver null
     * (y arriesgarnos a un NullPointerException), Optional obliga a quien lo usa
     * a pensar que hacer si viene vacio.
     *
     * @param id id a buscar
     * @return Optional con el objeto, o Optional vacio si no existe
     * @throws CrediYaException si falla la base de datos
     */
    Optional<T> buscarPorId(int id) throws CrediYaException;
}
