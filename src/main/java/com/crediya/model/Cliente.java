package com.crediya.model;

/**
 * Cliente de CrediYa (la persona que pide el prestamo).
 *
 * POR QUE EXISTE:
 *   El enunciado pide registrar clientes con id, nombre, documento, correo y
 *   telefono, y cada prestamo pertenece a un cliente.
 *
 * COMO FUNCIONA:
 *   Hereda de Persona los datos comunes y solo agrega el telefono.
 */
public class Cliente extends Persona {

    private String telefono; // se guarda como texto porque no se hacen cuentas con el

    /**
     * Constructor completo: se usa cuando el cliente viene de la BD (ya tiene id).
     *
     * @param id        id en la base de datos
     * @param nombre    nombre completo
     * @param documento numero de documento
     * @param correo    correo electronico
     * @param telefono  numero de telefono
     */
    public Cliente(int id, String nombre, String documento, String correo, String telefono) {
        super(id, nombre, documento, correo);
        this.telefono = telefono;
    }

    /**
     * Constructor sin id: se usa al registrar un cliente nuevo.
     * Por que: el id lo genera MySQL al guardarlo.
     */
    public Cliente(String nombre, String documento, String correo, String telefono) {
        this(0, nombre, documento, correo, telefono);
    }

    /** Implementacion del metodo abstracto de Persona (POLIMORFISMO). */
    @Override
    public String getTipo() {
        return "CLIENTE";
    }

    /**
     * Linea que se guarda en clientes.txt.
     * Orden de columnas: id;nombre;documento;correo;telefono
     */
    @Override
    public String toLineaArchivo() {
        return getId() + ";" + getNombre() + ";" + getDocumento() + ";" + getCorreo() + ";" + telefono;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /** Reutiliza el toString de Persona y le agrega el telefono. */
    @Override
    public String toString() {
        return super.toString() + " | Tel: " + telefono;
    }
}
