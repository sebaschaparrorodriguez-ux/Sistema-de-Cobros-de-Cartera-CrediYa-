package com.crediya.model;

/**
 * Roles que puede tener un empleado dentro de CrediYa.
 *
 * POR QUE EXISTE:
 *   Si el rol fuera un String libre, alguien podria escribir "asesorr" o
 *   "Cobradora" y el sistema tendria roles inventados. Con un enum solo se
 *   pueden usar estos tres valores y el compilador nos avisa si hay un error.
 *
 * COMO FUNCIONA:
 *   En la BD se guarda el nombre del rol como texto (rol.name()) y al leerlo
 *   se convierte otra vez al enum con Rol.valueOf(...).
 */
public enum Rol {
    ASESOR,        // atiende a los clientes y crea los prestamos
    COBRADOR,      // se encarga de recoger los pagos
    ADMINISTRADOR  // administra la empresa
}
