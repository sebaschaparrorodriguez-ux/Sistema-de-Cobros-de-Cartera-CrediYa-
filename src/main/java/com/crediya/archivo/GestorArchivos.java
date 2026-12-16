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
 * Guarda y lee los archivos de texto del sistema.
 *
 * POR QUE EXISTE:
 *   El enunciado pide persistir la informacion tambien en archivos
 *   (empleados.txt, clientes.txt, prestamos.txt y pagos.txt). Toda la logica
 *   de archivos esta en esta clase para que los servicios no tengan que saber
 *   como se escribe un archivo (principio de Responsabilidad Unica).
 *
 * COMO FUNCIONA:
 *   - Los archivos quedan en la carpeta "datos" del proyecto.
 *   - Cada linea es un registro y los campos van separados por punto y coma.
 *   - La primera linea es el encabezado con el nombre de las columnas.
 *   - Cada vez que algo cambia, el servicio vuelve a escribir el archivo
 *     completo con lo que hay en la BD, asi el archivo y la BD siempre coinciden.
 */
public class GestorArchivos {

    // Carpeta donde quedan los .txt (relativa a donde se ejecuta el programa)
    private static final String CARPETA = "datos";

    /**
     * Escribe un archivo completo con las lineas que se le pasen.
     *
     * Por que se sobreescribe el archivo completo: es mas simple que buscar y cambiar una
     * linea, y garantiza que el archivo quede igual a la base de datos.
     *
     * Como funciona:
     *   1. Crea la carpeta "datos" si no existe.
     *   2. Abre el archivo con BufferedWriter (escribe por bloques, mas rapido).
     *   3. Escribe el encabezado y despues cada linea.
     *   El try-with-resources cierra el archivo solo, aunque haya un error.
     *
     * @param nombreArchivo nombre del archivo (ej: "clientes.txt")
     * @param encabezado    primera linea con los nombres de las columnas
     * @param lineas        registros a escribir, uno por linea
     * @throws CrediYaException si no se puede escribir el archivo
     */
    public void guardar(String nombreArchivo, String encabezado, List<String> lineas) throws CrediYaException {
        // 1. Si la carpeta datos no existe, la creamos
        File carpeta = new File(CARPETA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // 2 y 3. Escribimos el archivo en UTF-8 para que las tildes queden bien
        File archivo = new File(carpeta, nombreArchivo);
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
     *
     * Por que existe: desde el menu de reportes se puede ver el contenido de
     * los archivos para comprobar que se estan guardando bien.
     *
     * Como funciona: si el archivo no existe devuelve una lista vacia (no es un
     * error, simplemente no se ha generado). Si existe, salta la primera linea
     * (encabezado) y agrega a la lista cada linea que no este en blanco.
     *
     * @param nombreArchivo nombre del archivo a leer
     * @return lista con las lineas del archivo (sin encabezado)
     * @throws CrediYaException si el archivo existe pero no se puede leer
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
            // readLine() devuelve null cuando se acaba el archivo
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
