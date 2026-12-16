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
 * Clase principal del programa CrediYa (aqui esta el metodo main).
 *
 * POR QUE EXISTE:
 *   Es el punto de entrada. Su trabajo es "armar" el programa: crear cada
 *   objeto y pasarle los objetos que necesita, en el orden correcto.
 *
 * COMO FUNCIONA:
 *   El programa esta organizado por capas y cada capa usa la de abajo:
 *
 *       Menus (ui)  ->  Servicios (service)  ->  DAO (dao)  ->  MySQL
 *                                            ->  GestorArchivos  ->  .txt
 *
 *   Por eso se crean de abajo hacia arriba: primero los DAO, despues los
 *   servicios (que reciben los DAO) y al final los menus (que reciben los
 *   servicios). A esto se le llama INYECCION DE DEPENDENCIAS por constructor:
 *   ninguna clase crea sus propias dependencias, se las pasan desde aqui.
 */
public class App {

    /**
     * Arranca el programa.
     *
     * @param args argumentos de la linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        System.out.println("Iniciando CrediYa...");

        // ---------------------------------------------------------------
        // 1. PROBAR LA CONEXION CON MYSQL
        // Por que: si MySQL esta apagado o la clave esta mal, es mejor avisar
        // de una vez y cerrar, en vez de dejar que cada opcion del menu falle.
        // La conexion se abre en un try-with-resources y se cierra enseguida.
        // ---------------------------------------------------------------
        try (Connection prueba = ConexionBD.getInstancia().getConexion()) {
            System.out.println("Conexion con MySQL exitosa.");
        } catch (CrediYaException e) {
            System.out.println("[ERROR] " + e.getMessage());
            System.out.println("El programa se cerrara.");
            return;
        } catch (Exception e) {
            // Solo puede pasar si falla al CERRAR la conexion de prueba; no es grave
            System.out.println("[ERROR] Problema cerrando la conexion de prueba: " + e.getMessage());
        }

        // ---------------------------------------------------------------
        // 2. CAPA DE DATOS: DAOs (MySQL) y gestor de archivos (.txt)
        // ---------------------------------------------------------------
        GestorArchivos archivos = new GestorArchivos();
        EmpleadoDAO empleadoDAO = new EmpleadoDAO();
        ClienteDAO clienteDAO = new ClienteDAO();
        PrestamoDAO prestamoDAO = new PrestamoDAO();
        PagoDAO pagoDAO = new PagoDAO();

        // ---------------------------------------------------------------
        // 3. CAPA DE LOGICA: servicios
        // Cada servicio recibe por el constructor lo que necesita.
        // GestorPrestamos es la lista de prestamos en memoria (Actividad 2).
        // ---------------------------------------------------------------
        EmpleadoService empleadoService = new EmpleadoService(empleadoDAO, archivos);
        ClienteService clienteService = new ClienteService(clienteDAO, archivos);
        GestorPrestamos gestorPrestamos = new GestorPrestamos();
        PrestamoService prestamoService = new PrestamoService(prestamoDAO, gestorPrestamos, clienteService,
                empleadoService, archivos);
        PagoService pagoService = new PagoService(pagoDAO, prestamoService, archivos);
        ReporteService reporteService = new ReporteService(prestamoService, clienteService);

        // ---------------------------------------------------------------
        // 4. ACTUALIZAR ESTADOS DE MORA
        // Por que: la mora depende de la fecha. Un prestamo que estaba al dia
        // el mes pasado puede estar atrasado hoy, asi que al arrancar se
        // revisan todos y se les pone "Mora" o "Activo" segun corresponda.
        // Si falla no se cierra el programa, solo se avisa.
        // ---------------------------------------------------------------
        try {
            int cambios = prestamoService.actualizarEstadosMora();
            if (cambios > 0) {
                System.out.println("Se actualizo el estado (Activo/Mora) de " + cambios + " prestamo(s).");
            }
        } catch (CrediYaException e) {
            System.out.println("[AVISO] No se pudieron actualizar los estados de mora: " + e.getMessage());
        }

        // ---------------------------------------------------------------
        // 5. CAPA DE PRESENTACION: menus
        // Todos comparten la misma Consola (un solo Scanner para el teclado).
        // El menu principal recibe los submenus en el orden en que se muestran.
        // ---------------------------------------------------------------
        Consola consola = new Consola();
        MenuPrincipal menuPrincipal = new MenuPrincipal(consola,
                new MenuEmpleados(consola, empleadoService),
                new MenuClientes(consola, clienteService, prestamoService),
                new MenuPrestamos(consola, prestamoService),
                new MenuPagos(consola, pagoService, prestamoService),
                new MenuReportes(consola, reporteService, empleadoService, clienteService,
                        prestamoService, pagoService, archivos)
        );

        // ---------------------------------------------------------------
        // 6. ARRANCAR: el programa se queda en el menu hasta que se escoja "Salir"
        // ---------------------------------------------------------------
        menuPrincipal.mostrar();
        System.out.println("¡Gracias por usar CrediYa! Hasta pronto.");
    }
}
