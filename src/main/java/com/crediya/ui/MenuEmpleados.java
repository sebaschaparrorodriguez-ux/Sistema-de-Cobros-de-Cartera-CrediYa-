package com.crediya.ui;

import com.crediya.exception.CrediYaException;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;
import com.crediya.service.EmpleadoService;

/**
 * Menu del modulo de empleados: registrar, listar y buscar.
 */
public class MenuEmpleados extends MenuBase {

    private final EmpleadoService empleadoService;

    public MenuEmpleados(Consola consola, EmpleadoService empleadoService) {
        super(consola);
        this.empleadoService = empleadoService;
    }

    @Override
    protected String getTitulo() {
        return "MODULO DE EMPLEADOS";
    }

    @Override
    protected String[] getOpciones() {
        return new String[]{"Registrar empleado", "Listar empleados", "Buscar empleado por ID"};
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws CrediYaException {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> imprimirLista(empleadoService.listar(), "No hay empleados registrados.");
            case 3 -> buscar();
        }
    }

    // Pide los datos del empleado y lo registra
    private void registrar() throws CrediYaException {
        String nombre = consola.leerTexto("Nombre: ");
        String documento = consola.leerTexto("Documento: ");
        Rol rol = leerRol();
        String correo = consola.leerTexto("Correo: ");
        double salario = consola.leerDecimal("Salario: ");

        Empleado empleado = empleadoService.registrar(nombre, documento, rol, correo, salario);
        consola.exito("Empleado registrado con ID " + empleado.getId());
    }

    // Muestra los roles del enum y deja escoger uno
    private Rol leerRol() {
        Rol[] roles = Rol.values();
        System.out.println("Roles disponibles:");
        for (int i = 0; i < roles.length; i++) {
            System.out.println("  " + (i + 1) + ". " + roles[i]);
        }
        while (true) {
            int op = consola.leerEntero("Escoja el rol: ");
            if (op >= 1 && op <= roles.length) {
                return roles[op - 1];
            }
            consola.error("Rol no valido");
        }
    }

    private void buscar() throws CrediYaException {
        int id = consola.leerEntero("ID del empleado: ");
        System.out.println(empleadoService.buscar(id));
    }
}
