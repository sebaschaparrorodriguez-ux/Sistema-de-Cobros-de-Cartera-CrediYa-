package com.crediya.model;

/**
 * Clase abstracta Persona.
 * Tiene los datos que comparten los empleados y los clientes
 * (id, nombre, documento y correo). Asi no repetimos codigo (HERENCIA).
 * Es abstracta porque no tiene sentido crear una "Persona" sola,
 * siempre va a ser un Empleado o un Cliente.
 */
public abstract class Persona {

    // Atributos privados (ENCAPSULAMIENTO): solo se acceden con getters y setters
    private int id;
    private String nombre;
    private String documento;
    private String correo;

    // Constructor que usan las clases hijas con super(...)
    public Persona(int id, String nombre, String documento, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
    }

    /**
     * Metodo abstracto: cada clase hija dice que tipo de persona es.
     * Esto es POLIMORFISMO, porque cada una lo implementa a su manera.
     */
    public abstract String getTipo();

    /**
     * Metodo abstracto: cada clase hija arma su propia linea
     * para guardarse en el archivo de texto.
     */
    public abstract String toLineaArchivo();

    // ----- Getters y Setters -----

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

    // Texto que se muestra cuando imprimimos la persona en consola
    @Override
    public String toString() {
        return "[" + getTipo() + "] ID: " + id + " | " + nombre + " | Doc: " + documento + " | " + correo;
    }
}
