package com.crediya.model;

/**
 * Roles que puede tener un empleado dentro de CrediYa.
 * Usamos un enum para que no se escriban roles inventados.
 */
public enum Rol {
    ASESOR,        // atiende a los clientes y crea los prestamos
    COBRADOR,      // se encarga de recoger los pagos
    ADMINISTRADOR  // administra la empresa
}
