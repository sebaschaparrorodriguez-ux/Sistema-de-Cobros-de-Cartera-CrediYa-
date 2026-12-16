package com.crediya.model;

/**
 * Empleado de CrediYa (la persona que otorga o cobra los prestamos).
 *
 * POR QUE EXISTE:
 *   El enunciado pide registrar empleados con id, nombre, documento, rol,
 *   correo y salario, y cada prestamo queda asociado al empleado que lo dio.
 *
 * COMO FUNCIONA:
 *   Hereda de Persona los datos comunes (id, nombre, documento, correo) y
 *   solo agrega lo propio de un empleado: el rol y el salario.
 */
public class Empleado extends Persona {

    private Rol rol;        // ASESOR, COBRADOR o ADMINISTRADOR
    private double salario; // salario mensual

    /**
     * Constructor completo: se usa cuando el empleado viene de la BD (ya tiene id).
     *
     * @param id        id en la base de datos
     * @param nombre    nombre completo
     * @param documento numero de documento
     * @param rol       rol dentro de la empresa
     * @param correo    correo electronico
     * @param salario   salario mensual
     */
    public Empleado(int id, String nombre, String documento, Rol rol, String correo, double salario) {
        super(id, nombre, documento, correo); // los datos comunes los guarda Persona
        this.rol = rol;
        this.salario = salario;
    }

    /**
     * Constructor sin id: se usa al registrar un empleado nuevo.
     * Por que: el id todavia no existe, lo genera MySQL al guardarlo.
     */
    public Empleado(String nombre, String documento, Rol rol, String correo, double salario) {
        this(0, nombre, documento, rol, correo, salario);
    }

    /** Implementacion del metodo abstracto de Persona (POLIMORFISMO). */
    @Override
    public String getTipo() {
        return "EMPLEADO";
    }

    /**
     * Linea que se guarda en empleados.txt.
     * Orden de columnas: id;nombre;documento;rol;correo;salario
     */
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

    /** Reutiliza el toString de Persona y le agrega el rol y el salario con formato de plata. */
    @Override
    public String toString() {
        return super.toString() + " | Rol: " + rol + " | Salario: $" + String.format("%,.2f", salario);
    }
}
