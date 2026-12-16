package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.Repositorio;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;
import com.crediya.util.Validador;

import java.util.List;

/**
 * Logica del modulo de empleados.
 * Aqui se valida todo antes de guardar, y despues de guardar
 * se actualiza el archivo empleados.txt.
 *
 * Recibe el repositorio por el constructor (inyeccion de dependencias),
 * asi esta clase no sabe si los datos vienen de MySQL o de otro lado.
 */
public class EmpleadoService {

    private static final String ARCHIVO = "empleados.txt";
    private static final String ENCABEZADO = "id;nombre;documento;rol;correo;salario";

    private final Repositorio<Empleado> repositorio;
    private final GestorArchivos archivos;

    public EmpleadoService(Repositorio<Empleado> repositorio, GestorArchivos archivos) {
        this.repositorio = repositorio;
        this.archivos = archivos;
    }

    /**
     * Registra un empleado nuevo.
     * 1. Valida los datos.  2. Revisa que el documento no exista.
     * 3. Lo guarda en MySQL.  4. Actualiza el archivo de texto.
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

        // 2. Revisamos con un Stream si ya hay un empleado con ese documento
        boolean existe = repositorio.listar().stream()
                .anyMatch(e -> e.getDocumento().equals(documento));
        if (existe) {
            throw new DatoInvalidoException("Ya existe un empleado con el documento " + documento);
        }

        // 3. Guardamos en la base de datos
        Empleado empleado = new Empleado(nombre.trim(), documento, rol, correo.trim(), salario);
        repositorio.guardar(empleado);

        // 4. Persistimos tambien en el archivo
        exportarArchivo();
        return empleado;
    }

    // Devuelve todos los empleados
    public List<Empleado> listar() throws CrediYaException {
        return repositorio.listar();
    }

    // Busca un empleado por id, si no existe lanza NoEncontradoException
    public Empleado buscar(int id) throws CrediYaException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un empleado con id " + id));
    }

    /**
     * Escribe todos los empleados en empleados.txt.
     * Usamos map con referencia a metodo para convertir cada empleado en una linea.
     */
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = repositorio.listar().stream()
                .map(Empleado::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
