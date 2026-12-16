package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.Repositorio;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;
import com.crediya.util.Validador;

import java.util.List;

/**
 * Logica del modulo de empleados.
 *
 * POR QUE EXISTE:
 *   El enunciado pide registrar y consultar empleados, con persistencia en
 *   archivo y en base de datos. Esta clase pone las reglas (validaciones,
 *   documento unico) entre el menu y el DAO.
 *
 * COMO FUNCIONA:
 *   Recibe el repositorio como la INTERFAZ Repositorio<Empleado> y no como
 *   EmpleadoDAO. Por que: asi esta clase no sabe si los datos vienen de MySQL
 *   o de otro lado (principio de Inversion de Dependencias de SOLID).
 *   Despues de cada registro actualiza empleados.txt.
 */
public class EmpleadoService {

    // Nombre del archivo y su primera linea
    private static final String ARCHIVO = "empleados.txt";
    private static final String ENCABEZADO = "id;nombre;documento;rol;correo;salario";

    private final Repositorio<Empleado> repositorio;
    private final GestorArchivos archivos;

    /** Recibe las dependencias desde App (inyeccion por constructor). */
    public EmpleadoService(Repositorio<Empleado> repositorio, GestorArchivos archivos) {
        this.repositorio = repositorio;
        this.archivos = archivos;
    }

    /**
     * Registra un empleado nuevo.
     *
     * Como funciona:
     *   1. Valida cada dato con la clase Validador.
     *   2. Revisa con un Stream (anyMatch) que no exista otro empleado con el
     *      mismo documento. Por que aqui y no solo en la BD: la BD tambien lo
     *      impide (UNIQUE), pero asi el usuario recibe un mensaje claro.
     *   3. Lo guarda en MySQL.
     *   4. Actualiza empleados.txt.
     *
     * @param nombre    nombre completo
     * @param documento numero de documento (solo numeros)
     * @param rol       rol en la empresa
     * @param correo    correo electronico
     * @param salario   salario mensual (mayor que 0)
     * @return el empleado registrado, con su id
     * @throws CrediYaException si algun dato no es valido o falla la BD
     */
    public Empleado registrar(String nombre, String documento, Rol rol, String correo, double salario)
            throws CrediYaException {
        // 1. Validaciones
        Validador.noVacio(nombre, "nombre");
        Validador.soloNumeros(documento, "documento");
        Validador.correo(correo);
        Validador.positivo(salario, "salario");
        if (rol == null) {
            throw new DatoInvalidoException("Debe escoger un rol");
        }

        // 2. anyMatch devuelve true si algun empleado cumple la condicion de la lambda
        boolean existe = repositorio.listar().stream()
                .anyMatch(e -> e.getDocumento().equals(documento));
        if (existe) {
            throw new DatoInvalidoException("Ya existe un empleado con el documento " + documento);
        }

        // 3. Guardamos en la base de datos (trim quita espacios al inicio y al final)
        Empleado empleado = new Empleado(nombre.trim(), documento, rol, correo.trim(), salario);
        repositorio.guardar(empleado);

        // 4. Persistimos tambien en el archivo
        exportarArchivo();
        return empleado;
    }

    /**
     * Devuelve todos los empleados.
     *
     * @return lista de empleados
     * @throws CrediYaException si falla la BD
     */
    public List<Empleado> listar() throws CrediYaException {
        return repositorio.listar();
    }

    /**
     * Busca un empleado por id.
     *
     * Como funciona: el DAO devuelve un Optional; si viene vacio, orElseThrow
     * lanza la NoEncontradoException que se crea en la lambda.
     *
     * @param id id del empleado
     * @return el empleado encontrado
     * @throws CrediYaException si no existe o falla la BD
     */
    public Empleado buscar(int id) throws CrediYaException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un empleado con id " + id));
    }

    /**
     * Escribe todos los empleados en empleados.txt.
     *
     * Como funciona: map con referencia a metodo (Empleado::toLineaArchivo)
     * convierte cada empleado en una linea de texto, y GestorArchivos escribe
     * el archivo completo.
     *
     * @throws CrediYaException si falla la BD o el archivo
     */
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = repositorio.listar().stream()
                .map(Empleado::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
