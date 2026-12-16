package com.crediya.db;

import com.crediya.exception.CrediYaException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Maneja la conexion con MySQL usando JDBC (patron SINGLETON).
 *
 * POR QUE EXISTE:
 *   Todos los DAO necesitan conectarse a la misma base de datos con los mismos
 *   datos (url, usuario y clave). En vez de que cada DAO lea la configuracion,
 *   esta clase lo hace UNA sola vez y todos le piden la conexion a ella.
 *
 * POR QUE SINGLETON:
 *   Solo tiene sentido que exista un objeto ConexionBD en el programa entero.
 *   El patron Singleton lo garantiza: el constructor es privado (nadie puede
 *   hacer new ConexionBD()) y la unica forma de obtenerla es getInstancia().
 *
 * COMO FUNCIONA:
 *   1. La primera vez que alguien llama getInstancia() se crea el objeto y se
 *      lee el archivo db.properties.
 *   2. Las siguientes veces se devuelve el mismo objeto ya creado.
 *   3. getConexion() abre una conexion nueva con esos datos. Quien la pide la
 *      cierra al terminar (los DAO usan try-with-resources).
 */
public class ConexionBD {

    // La unica instancia de la clase. Es static para que se comparta en el programa entero.
    private static ConexionBD instancia;

    // Datos de conexion leidos de db.properties
    private String url;
    private String usuario;
    private String clave;

    /**
     * Constructor PRIVADO: es la clave del patron Singleton.
     * Por que: asi nadie de afuera puede crear otra instancia con new.
     *
     * @throws CrediYaException si no se puede leer db.properties
     */
    private ConexionBD() throws CrediYaException {
        cargarConfiguracion();
    }

    /**
     * Devuelve la unica instancia de ConexionBD.
     *
     * Como funciona: si todavia no existe la crea (y lee la configuracion);
     * si ya existe devuelve la misma. Esto se llama "inicializacion perezosa":
     * el objeto se crea solo cuando se necesita por primera vez.
     *
     * @return la instancia unica
     * @throws CrediYaException si no se puede leer db.properties
     */
    public static ConexionBD getInstancia() throws CrediYaException {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Lee el archivo db.properties con los datos de MySQL.
     *
     * Por que existe: la clave de MySQL no se escribe en el codigo (se subiria a
     * GitHub). Se guarda en un archivo aparte que esta en el .gitignore y cada
     * persona pone su propia clave.
     *
     * Como funciona: abre el archivo con try-with-resources (se cierra solo),
     * lo carga en un objeto Properties y saca cada valor por su nombre.
     *
     * @throws CrediYaException si el archivo no existe, con instrucciones para crearlo
     */
    private void cargarConfiguracion() throws CrediYaException {
        Properties props = new Properties();
        try (InputStream entrada = new FileInputStream("db.properties")) {
            props.load(entrada);
        } catch (IOException e) {
            throw new CrediYaException("No se encontro el archivo db.properties. "
                    + "Copia db.properties.example, renombralo a db.properties y pon tu clave de MySQL.", e);
        }
        url = props.getProperty("db.url");
        usuario = props.getProperty("db.usuario");
        clave = props.getProperty("db.clave");
    }

    /**
     * Abre una conexion nueva con la base de datos crediya_db.
     *
     * Por que una conexion nueva cada vez: asi cada consulta usa su propia
     * conexion y la cierra al terminar, y no queda ninguna conexion abierta
     * ocupando recursos de MySQL.
     *
     * @return conexion abierta (quien la usa debe cerrarla)
     * @throws CrediYaException si MySQL esta apagado o los datos estan mal
     */
    public Connection getConexion() throws CrediYaException {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new CrediYaException("No se pudo conectar a MySQL. Revisa que el servicio este prendido "
                    + "y que los datos de db.properties esten bien. Detalle: " + e.getMessage(), e);
        }
    }
}
