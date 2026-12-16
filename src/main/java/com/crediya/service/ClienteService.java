package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.Repositorio;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.model.Cliente;
import com.crediya.util.Validador;

import java.util.List;

/**
 * Logica del modulo de clientes.
 *
 * POR QUE EXISTE:
 *   El enunciado pide registrar y listar clientes. Esta clase valida los
 *   datos antes de guardarlos y mantiene clientes.txt igual a la BD.
 *   Tambien la usan PrestamoService y ReporteService para buscar clientes.
 *
 * COMO FUNCIONA:
 *   Igual que EmpleadoService: depende de la interfaz Repositorio<Cliente>
 *   (no de MySQL directamente) y despues de registrar actualiza el archivo.
 */
public class ClienteService {

    // Nombre del archivo y su primera linea
    private static final String ARCHIVO = "clientes.txt";
    private static final String ENCABEZADO = "id;nombre;documento;correo;telefono";

    private final Repositorio<Cliente> repositorio;
    private final GestorArchivos archivos;

    /** Recibe las dependencias desde App (inyeccion por constructor). */
    public ClienteService(Repositorio<Cliente> repositorio, GestorArchivos archivos) {
        this.repositorio = repositorio;
        this.archivos = archivos;
    }

    /**
     * Registra un cliente nuevo.
     *
     * Como funciona:
     *   1. Valida nombre, documento, correo y telefono.
     *   2. Revisa con anyMatch que el documento no este repetido.
     *   3. Lo guarda en MySQL y actualiza clientes.txt.
     *
     * @param nombre    nombre completo
     * @param documento numero de documento (solo numeros)
     * @param correo    correo electronico
     * @param telefono  telefono (solo numeros)
     * @return el cliente registrado, con su id
     * @throws CrediYaException si algun dato no es valido o falla la BD
     */
    public Cliente registrar(String nombre, String documento, String correo, String telefono)
            throws CrediYaException {
        // 1. Validaciones de los datos
        Validador.noVacio(nombre, "nombre");
        Validador.soloNumeros(documento, "documento");
        Validador.correo(correo);
        Validador.soloNumeros(telefono, "telefono");

        // 2. No se puede repetir el documento
        boolean existe = repositorio.listar().stream()
                .anyMatch(c -> c.getDocumento().equals(documento));
        if (existe) {
            throw new DatoInvalidoException("Ya existe un cliente con el documento " + documento);
        }

        // 3. Guardamos en la BD y en el archivo
        Cliente cliente = new Cliente(nombre.trim(), documento, correo.trim(), telefono);
        repositorio.guardar(cliente);
        exportarArchivo();
        return cliente;
    }

    /**
     * Devuelve todos los clientes.
     *
     * @return lista de clientes
     * @throws CrediYaException si falla la BD
     */
    public List<Cliente> listar() throws CrediYaException {
        return repositorio.listar();
    }

    /**
     * Busca un cliente por id.
     *
     * Por que existe: ademas del menu, lo usa PrestamoService para validar
     * que el cliente exista antes de crearle un prestamo.
     *
     * @param id id del cliente
     * @return el cliente encontrado
     * @throws CrediYaException si no existe (NoEncontradoException) o falla la BD
     */
    public Cliente buscar(int id) throws CrediYaException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un cliente con id " + id));
    }

    /**
     * Escribe todos los clientes en clientes.txt.
     *
     * @throws CrediYaException si falla la BD o el archivo
     */
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = repositorio.listar().stream()
                .map(Cliente::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
