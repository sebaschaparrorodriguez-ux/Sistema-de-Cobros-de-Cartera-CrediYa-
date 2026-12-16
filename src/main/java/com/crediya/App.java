package com.crediya;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.ClienteDAO;
import com.crediya.dao.EmpleadoDAO;
import com.crediya.dao.PagoDAO;
import com.crediya.dao.PrestamoDAO;
import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
import com.crediya.service.ClienteService;
import com.crediya.service.EmpleadoService;
import com.crediya.service.GestorPrestamos;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;
import com.crediya.service.ReporteService;
import com.crediya.ui.Consola;
import com.crediya.ui.MenuClientes;
import com.crediya.ui.MenuEmpleados;
import com.crediya.ui.MenuPagos;
import com.crediya.ui.MenuPrestamos;
import com.crediya.ui.MenuPrincipal;
import com.crediya.ui.MenuReportes;

import java.sql.Connection;

/**
 * Clase principal del programa CrediYa.
 * Aqui se crean todos los objetos y se conectan entre si
 * (DAO -> Service -> Menu) y luego se muestra el menu principal.
 */
public class App {

    public static void main(String[] args) {
        System.out.println("Iniciando CrediYa...");

        // 1. Probamos la conexion con MySQL antes de mostrar el menu
        try (Connection prueba = ConexionBD.getInstancia().getConexion()) {
            System.out.println("Conexion con MySQL exitosa.");
        } catch (CrediYaException e) {
            System.out.println("[ERROR] " + e.getMessage());
            System.out.println("El programa se cerrara.");
            return;
        } catch (Exception e) {
            System.out.println("[ERROR] Problema cerrando la conexion de prueba: " + e.getMessage());
        }

        // 2. Creamos la capa de datos (DAO) y el gestor de archivos
        GestorArchivos archivos = new GestorArchivos();
        EmpleadoDAO empleadoDAO = new EmpleadoDAO();
        ClienteDAO clienteDAO = new ClienteDAO();
        PrestamoDAO prestamoDAO = new PrestamoDAO();
        PagoDAO pagoDAO = new PagoDAO();

        // 3. Creamos los servicios y les pasamos lo que necesitan (inyeccion por constructor)
        EmpleadoService empleadoService = new EmpleadoService(empleadoDAO, archivos);
        ClienteService clienteService = new ClienteService(clienteDAO, archivos);
        GestorPrestamos gestorPrestamos = new GestorPrestamos(); // lista de prestamos en memoria
        PrestamoService prestamoService = new PrestamoService(prestamoDAO, gestorPrestamos, clienteService,
                empleadoService, archivos);
        PagoService pagoService = new PagoService(pagoDAO, prestamoService, archivos);
        ReporteService reporteService = new ReporteService(prestamoService, clienteService);

        // Al iniciar revisamos que prestamos estan atrasados para ponerles estado "Mora"
        try {
            int cambios = prestamoService.actualizarEstadosMora();
            if (cambios > 0) {
                System.out.println("Se actualizo el estado (Activo/Mora) de " + cambios + " prestamo(s).");
            }
        } catch (CrediYaException e) {
            System.out.println("[AVISO] No se pudieron actualizar los estados de mora: " + e.getMessage());
        }

        // 4. Creamos los menus
        Consola consola = new Consola();
        MenuPrincipal menuPrincipal = new MenuPrincipal(consola,
                new MenuEmpleados(consola, empleadoService),
                new MenuClientes(consola, clienteService, prestamoService),
                new MenuPrestamos(consola, prestamoService),
                new MenuPagos(consola, pagoService, prestamoService),
                new MenuReportes(consola, reporteService, empleadoService, clienteService,
                        prestamoService, pagoService, archivos)
        );

        // 5. Arrancamos el programa
        menuPrincipal.mostrar();
        System.out.println("¡Gracias por usar CrediYa! Hasta pronto.");
    }
}
