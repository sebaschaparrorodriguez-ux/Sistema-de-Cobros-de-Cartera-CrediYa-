package com.crediya.model;

/**
 * Clase abstracta con los datos que comparten empleados y clientes.
 *
 * POR QUE EXISTE:
 *   Un Empleado y un Cliente tienen datos en comun: id, nombre, documento y
 *   correo. En vez de escribir esos atributos dos veces, los ponemos aqui una
 *   sola vez y las dos clases heredan de Persona (HERENCIA).
 *   Es abstracta porque en CrediYa nunca existe una "persona" sola: siempre es
 *   un empleado o un cliente, asi que no se debe poder hacer new Persona().
 *
 * COMO FUNCIONA:
 *   - Guarda los atributos comunes como private (ENCAPSULAMIENTO).
 *   - Declara dos metodos abstractos (getTipo y toLineaArchivo) que cada hija
 *     implementa a su manera (POLIMORFISMO).
 */
public abstract class Persona {

    // Atributos comunes. Son private: solo se acceden con getters y setters.
    private int id;
    private String nombre;
    private String documento;
    private String correo;

    /**
     * Constructor que usan las clases hijas con super(...).
     *
     * @param id        id en la base de datos (0 si es nuevo)
     * @param nombre    nombre completo
     * @param documento numero de documento
     * @param correo    correo electronico
     */
    public Persona(int id, String nombre, String documento, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
    }

    /**
     * Dice que tipo de persona es ("EMPLEADO" o "CLIENTE").
     *
     * Por que existe: es un ejemplo de POLIMORFISMO. Cuando se imprime una
     * Persona, el toString() llama a getTipo() y Java ejecuta la version de la
     * clase hija que corresponda, sin que Persona sepa cual es.
     *
     * @return el tipo de persona
     */
    public abstract String getTipo();

    /**
     * Arma la linea que se guarda en el archivo de texto.
     *
     * Por que existe: empleados.txt y clientes.txt tienen columnas diferentes,
     * asi que cada hija sabe como escribirse a si misma.
     *
     * @return linea con los campos separados por punto y coma
     */
    public abstract String toLineaArchivo();

    // ----- Getters y Setters (acceso controlado a los atributos privados) -----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Texto que se muestra al imprimir la persona en consola.
     * Las clases hijas lo reutilizan con super.toString() y le agregan sus datos.
     */
    @Override
    public String toString() {
        return "[" + getTipo() + "] ID: " + id + " | " + nombre + " | Doc: " + documento + " | " + correo;
    }
}
