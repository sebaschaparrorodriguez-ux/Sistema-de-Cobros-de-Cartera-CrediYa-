package com.crediya.model;

/**
 * Cliente de CrediYa (la persona que pide el prestamo).
 * Hereda de Persona y le agrega el telefono.
 */
public class Cliente extends Persona {

    private String telefono;

    // Constructor completo (cuando ya tiene id de la BD)
    public Cliente(int id, String nombre, String documento, String correo, String telefono) {
        super(id, nombre, documento, correo);
        this.telefono = telefono;
    }

    // Constructor sin id (para registrar uno nuevo)
    public Cliente(String nombre, String documento, String correo, String telefono) {
        this(0, nombre, documento, correo, telefono);
    }

    @Override
    public String getTipo() {
        return "CLIENTE";
    }

    // Linea que se guarda en clientes.txt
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

    @Override
    public String toString() {
        return super.toString() + " | Tel: " + telefono;
    }
}
