package com.crediya.model;

/**
 * Empleado de CrediYa.
 * Hereda de Persona y le agrega el rol y el salario.
 */
public class Empleado extends Persona {

    private Rol rol;
    private double salario;

    // Constructor completo (se usa cuando el empleado ya viene de la BD con id)
    public Empleado(int id, String nombre, String documento, Rol rol, String correo, double salario) {
        super(id, nombre, documento, correo); // llamamos al constructor de Persona
        this.rol = rol;
        this.salario = salario;
    }

    // Constructor sin id (se usa al registrar uno nuevo, la BD le pone el id)
    public Empleado(String nombre, String documento, Rol rol, String correo, double salario) {
        this(0, nombre, documento, rol, correo, salario);
    }

    // Implementacion del metodo abstracto de Persona (POLIMORFISMO)
    @Override
    public String getTipo() {
        return "EMPLEADO";
    }

    // Linea que se guarda en empleados.txt separada por punto y coma
    @Override
    public String toLineaArchivo() {
        return getId() + ";" + getNombre() + ";" + getDocumento() + ";" + rol + ";" + getCorreo() + ";" + salario;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    @Override
    public String toString() {
        // Reutilizamos el toString de Persona y le agregamos lo propio del empleado
        return super.toString() + " | Rol: " + rol + " | Salario: $" + String.format("%,.2f", salario);
    }
}
