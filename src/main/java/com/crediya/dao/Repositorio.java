package com.crediya.dao;

import com.crediya.exception.CrediYaException;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz generica para los DAO (patron DAO = Data Access Object).
 * La <T> significa que sirve para cualquier tipo: Empleado, Cliente, Prestamo o Pago.
 *
 * Asi los servicios dependen de esta interfaz y no de MySQL directamente
 * (principio de Inversion de Dependencias de SOLID).
 */
public interface Repositorio<T> {

    // Guarda el objeto en la BD y devuelve el id que le asigno MySQL
    int guardar(T objeto) throws CrediYaException;

    // Trae todos los registros de la tabla
    List<T> listar() throws CrediYaException;

    // Busca uno por id. Optional porque puede que no exista.
    Optional<T> buscarPorId(int id) throws CrediYaException;
}
