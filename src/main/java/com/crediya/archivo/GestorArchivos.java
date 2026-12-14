package com.crediya.archivo;

import com.crediya.exception.CrediYaException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que se encarga de guardar y leer los archivos de texto
 * (empleados.txt, clientes.txt, prestamos.txt y pagos.txt).
 *
 * Todos los archivos se guardan en la carpeta "datos" del proyecto.
 * Cada linea es un registro y los campos van separados por punto y coma (;).
 */
public class GestorArchivos {

    // Carpeta donde quedan los .txt
    private static final String CARPETA = "datos";

    /**
     * Escribe el archivo completo con las lineas que le pasemos.
     * La primera linea es el encabezado con el nombre de las columnas.
     * Se sobreescribe todo el archivo para que quede igual a la base de datos.
     */
    public void guardar(String nombreArchivo, String encabezado, List<String> lineas) throws CrediYaException {
        // Si la carpeta datos no existe, la creamos
        File carpeta = new File(CARPETA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        File archivo = new File(carpeta, nombreArchivo);
        // try-with-resources: cierra el archivo solo aunque haya un error
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            escritor.write(encabezado);
            escritor.newLine();
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new CrediYaException("Error guardando el archivo " + nombreArchivo + ": " + e.getMessage(), e);
        }
    }

    /**
     * Lee todas las lineas de un archivo (sin el encabezado).
     * Si el archivo no existe devuelve una lista vacia.
     */
    public List<String> leer(String nombreArchivo) throws CrediYaException {
        List<String> lineas = new ArrayList<>();
        File archivo = new File(CARPETA, nombreArchivo);
        if (!archivo.exists()) {
            return lineas;
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            lector.readLine(); // saltamos el encabezado
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.isBlank()) {
                    lineas.add(linea);
                }
            }
        } catch (IOException e) {
            throw new CrediYaException("Error leyendo el archivo " + nombreArchivo + ": " + e.getMessage(), e);
        }
        return lineas;
    }
}
