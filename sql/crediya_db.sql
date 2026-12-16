-- =====================================================
-- Script de la base de datos del sistema CrediYa
-- Basado en el script guia del enunciado, con algunos ajustes:
--   1. Se agrega la columna saldo_pendiente en prestamos para
--      saber cuanto le falta pagar al cliente sin recalcular todo.
--   2. El documento de clientes y empleados es UNIQUE para que
--      no se registre dos veces la misma persona.
--   3. Los campos obligatorios quedan como NOT NULL.
--   4. El estado del prestamo por defecto es 'Activo'.
--   5. (Actividad 2) interes -> interes_mensual y cuotas -> plazo_meses,
--      y el estado ahora puede ser 'Activo', 'Pagado' o 'Mora'.
-- =====================================================

DROP DATABASE IF EXISTS crediya_db;
CREATE DATABASE crediya_db;
USE crediya_db;

-- Tabla de empleados (los que otorgan los prestamos)
CREATE TABLE empleados (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  rol VARCHAR(30) NOT NULL,
  correo VARCHAR(80) NOT NULL,
  salario DECIMAL(10,2) NOT NULL
);

-- Tabla de clientes (los que piden los prestamos)
CREATE TABLE clientes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  correo VARCHAR(80) NOT NULL,
  telefono VARCHAR(20) NOT NULL
);

-- Tabla de prestamos (actualizada con el script base de la actividad 2)
-- interes_mensual = porcentaje de interes MENSUAL (ej: 2.50 = 2.5% cada mes)
-- plazo_meses     = numero de meses para pagar
-- estado          = 'Activo', 'Pagado' o 'Mora'
-- Se dejan empleado_id, fecha_inicio y saldo_pendiente porque los usa el modulo de pagos
CREATE TABLE prestamos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id INT NOT NULL,
  empleado_id INT NOT NULL,
  monto DECIMAL(10,2) NOT NULL,
  interes_mensual DECIMAL(5,2) NOT NULL,
  plazo_meses INT NOT NULL,
  fecha_inicio DATE NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
  saldo_pendiente DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (cliente_id) REFERENCES clientes(id),
  FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

-- Tabla de pagos (abonos que se le hacen a un prestamo)
CREATE TABLE pagos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  prestamo_id INT NOT NULL,
  fecha_pago DATE NOT NULL,
  monto DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (prestamo_id) REFERENCES prestamos(id)
);

-- =====================================================
-- Datos de prueba (opcional) para no arrancar vacio
-- =====================================================
INSERT INTO empleados (nombre, documento, rol, correo, salario) VALUES
('Laura Gomez', '1010101010', 'ASESOR', 'laura.gomez@crediya.com', 2500000),
('Carlos Ruiz', '2020202020', 'COBRADOR', 'carlos.ruiz@crediya.com', 2200000),
('Ana Torres', '3030303030', 'ADMINISTRADOR', 'ana.torres@crediya.com', 4000000);

INSERT INTO clientes (nombre, documento, correo, telefono) VALUES
('Pedro Perez', '1001001001', 'pedro.perez@gmail.com', '3001234567'),
('Maria Lopez', '1002002002', 'maria.lopez@gmail.com', '3109876543'),
('Jorge Diaz', '1003003003', 'jorge.diaz@gmail.com', '3205554433');

-- Prestamo 1: al dia (empezo hoy) -> Activo
-- Prestamo 2: viejo y casi sin pagos -> Mora (y vencido)
-- Prestamo 3: ya pagado -> Pagado
-- total = monto + (monto * interes_mensual/100 * plazo_meses)
INSERT INTO prestamos (cliente_id, empleado_id, monto, interes_mensual, plazo_meses, fecha_inicio, estado, saldo_pendiente) VALUES
(1, 1, 1000000, 2.00, 12, CURDATE(), 'Activo', 1240000),
(2, 1, 500000, 3.00, 6, DATE_SUB(CURDATE(), INTERVAL 10 MONTH), 'Mora', 490000),
(3, 2, 300000, 2.00, 3, DATE_SUB(CURDATE(), INTERVAL 6 MONTH), 'Pagado', 0);

INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES
(2, DATE_SUB(CURDATE(), INTERVAL 9 MONTH), 100000),
(3, DATE_SUB(CURDATE(), INTERVAL 5 MONTH), 120000),
(3, DATE_SUB(CURDATE(), INTERVAL 4 MONTH), 198000);
