package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.Repositorio;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.model.Cliente;
import com.crediya.util.Validador;

import java.util.List;

/**
 * Logica del modulo de clientes.
 * Valida los datos, guarda en MySQL y actualiza clientes.txt.
 */
public class ClienteService {

    private static final String ARCHIVO = "clientes.txt";
    private static final String ENCABEZADO = "id;nombre;documento;correo;telefono";

    private final Repositorio<Cliente> repositorio;
    private final GestorArchivos archivos;

    public ClienteService(Repositorio<Cliente> repositorio, GestorArchivos archivos) {
        this.repositorio = repositorio;
        this.archivos = archivos;
    }

    /**
     * Registra un cliente nuevo despues de validar sus datos.
     */
    public Cliente registrar(String nombre, String documento, String correo, String telefono)
            throws CrediYaException {
        // Validaciones de los datos
        Validador.noVacio(nombre, "nombre");
        Validador.soloNumeros(documento, "documento");
        Validador.correo(correo);
        Validador.soloNumeros(telefono, "telefono");

        // No se puede repetir el documento
        boolean existe = repositorio.listar().stream()
                .anyMatch(c -> c.getDocumento().equals(documento));
        if (existe) {
            throw new DatoInvalidoException("Ya existe un cliente con el documento " + documento);
        }

        // Guardamos en la BD y en el archivo
        Cliente cliente = new Cliente(nombre.trim(), documento, correo.trim(), telefono);
        repositorio.guardar(cliente);
        exportarArchivo();
        return cliente;
    }

    // Devuelve todos los clientes
    public List<Cliente> listar() throws CrediYaException {
        return repositorio.listar();
    }

    // Busca un cliente por id
    public Cliente buscar(int id) throws CrediYaException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un cliente con id " + id));
    }

    // Escribe todos los clientes en clientes.txt
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = repositorio.listar().stream()
                .map(Cliente::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
