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
 * Clase que maneja la conexion con MySQL usando JDBC.
 *
 * Usa el patron SINGLETON: solo existe un objeto ConexionBD en todo el programa,
 * asi los datos de conexion (url, usuario, clave) se leen una sola vez.
 *
 * Los datos se leen del archivo db.properties que esta en la carpeta del proyecto.
 */
public class ConexionBD {

    // Unica instancia de la clase (Singleton)
    private static ConexionBD instancia;

    private String url;
    private String usuario;
    private String clave;

    // Constructor privado: nadie de afuera puede hacer "new ConexionBD()"
    private ConexionBD() throws CrediYaException {
        cargarConfiguracion();
    }

    /**
     * Devuelve la unica instancia. Si no existe todavia, la crea.
     */
    public static ConexionBD getInstancia() throws CrediYaException {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Lee el archivo db.properties con los datos de MySQL.
     * Si no existe, avisa al usuario como crearlo.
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
     * Abre una conexion nueva con la base de datos.
     * Quien la use debe cerrarla (lo hacemos con try-with-resources en los DAO).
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
