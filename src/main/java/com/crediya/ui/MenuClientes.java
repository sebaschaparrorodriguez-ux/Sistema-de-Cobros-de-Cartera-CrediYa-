package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Cliente;
import com.crediya.service.ClienteService;
import com.crediya.service.PrestamoService;

/**
 * Menu del modulo de clientes: registrar, listar y ver sus prestamos.
 *
 * POR QUE EXISTE:
 *   Es la pantalla del modulo de clientes que pide el enunciado.
 *
 * COMO FUNCIONA:
 *   Pide los datos y muestra resultados. La logica esta en ClienteService y,
 *   para los prestamos del cliente, en PrestamoService.
 */
public class MenuClientes extends MenuBase {

    private final ClienteService clienteService;
    private final PrestamoService prestamoService;

    public MenuClientes(Consola consola, ClienteService clienteService, PrestamoService prestamoService) {
        super(consola);
        this.clienteService = clienteService;
        this.prestamoService = prestamoService;
    }

    @Override
    protected String getTitulo() {
        return "MODULO DE CLIENTES";
    }

    @Override
    protected String[] getOpciones() {
        return new String[]{"Registrar cliente", "Listar clientes", "Consultar prestamos de un cliente"};
    }

    /** Llama al metodo que corresponde a cada opcion. */
    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> imprimirLista(clienteService.listar(), "No hay clientes registrados.");
            case 3 -> verPrestamos();
        }
    }

    /** Pide los datos del cliente y lo registra (el servicio valida los datos). */
    private void registrar() throws CrediYaException {
        String nombre = consola.leerTexto("Nombre: ");
        String documento = consola.leerTexto("Documento: ");
        String correo = consola.leerTexto("Correo: ");
        String telefono = consola.leerTexto("Telefono: ");

        Cliente cliente = clienteService.registrar(nombre, documento, correo, telefono);
        consola.exito("Cliente registrado con ID " + cliente.getId());
    }

    /**
     * Muestra el cliente y todos los prestamos que tiene.
     * Por que existe: el enunciado pide "consultar prestamos asociados" al cliente.
     */
    private void verPrestamos() throws CrediYaException {
        int id = consola.leerEntero("ID del cliente: ");
        System.out.println(clienteService.buscar(id));
        System.out.println("Prestamos asociados:");
        imprimirLista(prestamoService.listarPorCliente(id), "Este cliente no tiene prestamos.");
    }
}
