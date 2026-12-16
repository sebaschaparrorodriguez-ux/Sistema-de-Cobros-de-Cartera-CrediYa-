# Sistema de Cobros de Cartera "CrediYa"

Proyecto de clase: sistema de consola en Java para la empresa **CrediYa S.A.S.**, que se dedica a dar créditos personales.

Antes la empresa llevaba los préstamos en hojas de cálculo. Este programa le permite manejar **empleados, clientes, préstamos y pagos** desde la consola, y guarda la información en **MySQL (con JDBC)** y también en **archivos de texto**.

---

## 📋 Contenido

1. [Tecnologías](#-tecnologías)
2. [Estructura del proyecto](#-estructura-del-proyecto)
3. [Cómo ejecutarlo](#-cómo-ejecutarlo)
4. [Módulos del sistema](#-módulos-del-sistema)
5. [Reglas de negocio](#-reglas-de-negocio)
6. [Base de datos](#-base-de-datos)
7. [Archivos de texto](#-archivos-de-texto)
8. [Diagrama UML](#-diagrama-uml)
9. [POO, SOLID y patrones aplicados](#-poo-solid-y-patrones-aplicados)
10. [Ejemplos de uso](#-ejemplos-de-uso)

---

## 🛠 Tecnologías

| Herramienta | Uso |
|---|---|
| Java 17 | Lenguaje del proyecto |
| Maven | Manejo de dependencias y compilación |
| MySQL 8 | Base de datos |
| JDBC (mysql-connector-j) | Conexión entre Java y MySQL |

---

## 📁 Estructura del proyecto

```
CrediYa
├── pom.xml                      -> configuración de Maven
├── db.properties.example        -> plantilla con los datos de conexión a MySQL
├── sql/
│   └── crediya_db.sql           -> script de la base de datos (con datos de prueba)
├── docs/
│   └── diagrama-uml.md          -> diagrama UML de las clases principales
├── datos/                       -> archivos .txt que genera el programa
│   ├── empleados.txt
│   ├── clientes.txt
│   ├── prestamos.txt
│   └── pagos.txt
└── src/main/java/com/crediya/
    ├── App.java                 -> clase principal (main)
    ├── model/                   -> clases del negocio (Persona, Empleado, Cliente, Prestamo, Pago, enums)
    ├── calculo/                 -> cálculo de intereses (patrón Strategy)
    ├── db/                      -> conexión a MySQL (patrón Singleton)
    ├── dao/                     -> consultas SQL de cada tabla (patrón DAO)
    ├── archivo/                 -> lectura y escritura de los .txt
    ├── service/                 -> lógica del negocio y reportes (lambdas y streams)
    ├── exception/               -> excepciones propias del sistema
    ├── util/                    -> validaciones
    └── ui/                      -> menús de consola (patrón Template Method)
```

El programa está organizado por capas: **UI → Service → DAO → MySQL**. Cada capa solo habla con la de abajo.

---

## ▶ Cómo ejecutarlo

### 1. Crear la base de datos
Abrir **MySQL Workbench**, abrir el archivo [`sql/crediya_db.sql`](sql/crediya_db.sql) y ejecutarlo completo (botón del rayo ⚡).
Esto crea la base `crediya_db` con sus 4 tablas y unos datos de prueba.

### 2. Configurar la conexión
Copiar el archivo `db.properties.example`, renombrar la copia a `db.properties` y poner la clave de MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/crediya_db
db.usuario=root
db.clave=TU_CLAVE_AQUI
```

> El archivo `db.properties` está en el `.gitignore` para no subir la clave a GitHub.

### 3. Compilar y correr
Desde la carpeta del proyecto:

```bash
# Opción A: compilar y correr directo con Maven
mvn compile exec:java

# Opción B: generar el .jar y correrlo
mvn package
java -jar target/crediya.jar
```

También se puede abrir el proyecto en NetBeans, IntelliJ o VS Code como proyecto Maven y correr la clase `com.crediya.App`.

---

## 🧩 Módulos del sistema

| Módulo | Qué hace |
|---|---|
| **Empleados** | Registrar, listar y buscar empleados (id, nombre, documento, rol, correo, salario). |
| **Clientes** | Registrar y listar clientes (id, nombre, documento, correo, teléfono) y consultar sus préstamos. |
| **Préstamos** | Crear préstamos asociando un cliente y un empleado. Calcula solo el total con interés y la cuota mensual. Permite cambiar el estado (PENDIENTE / PAGADO). |
| **Pagos** | Registrar abonos, actualizar el saldo pendiente y ver el historial de pagos. |
| **Reportes** | Préstamos activos, vencidos, pagados, clientes morosos, resumen de cartera, préstamos por empleado, top de deudas y exportar/ver los archivos .txt. Todo con **lambdas y Stream API**. |

---

## 📐 Reglas de negocio

**Interés:** se usa **interés simple mensual**. El campo `interes` es el porcentaje que se cobra cada mes.

```
intereses     = monto × (interes / 100) × cuotas
total a pagar = monto + intereses
cuota mensual = total a pagar / cuotas
```

Ejemplo: $1.000.000 al 2% mensual en 12 cuotas → intereses $240.000 → total **$1.240.000** → cuota **$103.333,33**.

**Pagos:**
- Solo se puede abonar a préstamos en estado PENDIENTE.
- El abono no puede ser mayor al saldo pendiente.
- Cuando el saldo llega a 0, el préstamo pasa a **PAGADO** automáticamente.
- El pago y la actualización del saldo se hacen en una **transacción**: si algo falla, no se guarda nada.

**Préstamo vencido:** ya pasó la fecha final (fecha de inicio + número de cuotas en meses) y sigue PENDIENTE.

**Cliente moroso:** tiene al menos un préstamo en el que lleva pagado menos de lo que debería según las cuotas que ya pasaron.
Ejemplo: si el préstamo empezó hace 4 meses, ya debería haber pagado 4 cuotas; si pagó menos, está en mora.

**Validaciones:** el documento no se puede repetir, el documento y el teléfono solo aceptan números, el correo debe tener formato válido y los montos deben ser mayores que cero.

---

## 🗄 Base de datos

Se partió del script guía del enunciado y se le hicieron estos **ajustes**:

1. Se agregó la columna `saldo_pendiente` en `prestamos`, para saber cuánto falta por pagar sin tener que sumar todos los pagos cada vez.
2. `documento` es `UNIQUE` en `empleados` y `clientes` para no registrar dos veces a la misma persona.
3. Los campos obligatorios quedaron como `NOT NULL`.
4. El `estado` del préstamo tiene por defecto `'PENDIENTE'`.
5. Se agregaron datos de prueba (3 empleados, 3 clientes, 3 préstamos y 3 pagos).

```mermaid
erDiagram
    EMPLEADOS ||--o{ PRESTAMOS : otorga
    CLIENTES  ||--o{ PRESTAMOS : solicita
    PRESTAMOS ||--o{ PAGOS     : recibe

    EMPLEADOS {
        int id PK
        varchar nombre
        varchar documento UK
        varchar rol
        varchar correo
        decimal salario
    }
    CLIENTES {
        int id PK
        varchar nombre
        varchar documento UK
        varchar correo
        varchar telefono
    }
    PRESTAMOS {
        int id PK
        int cliente_id FK
        int empleado_id FK
        decimal monto
        decimal interes
        int cuotas
        date fecha_inicio
        varchar estado
        decimal saldo_pendiente
    }
    PAGOS {
        int id PK
        int prestamo_id FK
        date fecha_pago
        decimal monto
    }
```

---

## 📄 Archivos de texto

Cada vez que se registra o cambia algo, el programa vuelve a escribir el archivo correspondiente en la carpeta `datos/`, para que siempre quede igual a la base de datos. También se pueden generar todos a la vez desde **Reportes → Exportar todo a archivos .txt**.

Los campos van separados por `;` y la primera línea es el encabezado. Ejemplo de `clientes.txt`:

```
id;nombre;documento;correo;telefono
1;Pedro Perez;1001001001;pedro.perez@gmail.com;3001234567
2;Maria Lopez;1002002002;maria.lopez@gmail.com;3109876543
3;Jorge Diaz;1003003003;jorge.diaz@gmail.com;3205554433
```

---

## 📊 Diagrama UML

Diagrama de las clases principales (GitHub lo dibuja automáticamente). También está aparte en [`docs/diagrama-uml.md`](docs/diagrama-uml.md).

```mermaid
classDiagram
    direction TB

    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String documento
        -String correo
        +getTipo()* String
        +toLineaArchivo()* String
    }
    class Empleado {
        -Rol rol
        -double salario
        +getTipo() String
        +toLineaArchivo() String
    }
    class Cliente {
        -String telefono
        +getTipo() String
        +toLineaArchivo() String
    }
    class Rol {
        <<enumeration>>
        ASESOR
        COBRADOR
        ADMINISTRADOR
    }
    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
    }
    class Prestamo {
        -int id
        -int clienteId
        -int empleadoId
        -double monto
        -double interes
        -int cuotas
        -LocalDate fechaInicio
        -EstadoPrestamo estado
        -double saldoPendiente
        +getMontoTotal() double
        +getValorCuota() double
        +estaVencido(LocalDate) boolean
        +estaEnMora(LocalDate) boolean
    }
    class Pago {
        -int id
        -int prestamoId
        -LocalDate fechaPago
        -double monto
    }
    class CalculoInteres {
        <<interface>>
        +calcularMontoTotal(monto, interes, cuotas) double
        +calcularCuota(monto, interes, cuotas) double
    }
    class InteresSimple

    class Repositorio~T~ {
        <<interface>>
        +guardar(T) int
        +listar() List~T~
        +buscarPorId(int) Optional~T~
    }
    class EmpleadoDAO
    class ClienteDAO
    class PrestamoDAO {
        +actualizarEstado(int, EstadoPrestamo)
    }
    class PagoDAO {
        +registrarAbono(Pago, double, EstadoPrestamo) int
    }
    class ConexionBD {
        <<singleton>>
        -ConexionBD instancia$
        +getInstancia()$ ConexionBD
        +getConexion() Connection
    }
    class GestorArchivos {
        +guardar(nombre, encabezado, lineas)
        +leer(nombre) List~String~
    }

    class EmpleadoService
    class ClienteService
    class PrestamoService
    class PagoService
    class ReporteService

    class MenuBase {
        <<abstract>>
        +mostrar()
        #getTitulo()* String
        #getOpciones()* String[]
        #ejecutarOpcion(int)*
    }
    class MenuPrincipal
    class MenuEmpleados
    class MenuClientes
    class MenuPrestamos
    class MenuPagos
    class MenuReportes

    Persona <|-- Empleado
    Persona <|-- Cliente
    Empleado --> Rol
    Prestamo --> EstadoPrestamo
    Prestamo --> CalculoInteres
    CalculoInteres <|.. InteresSimple
    Cliente "1" -- "*" Prestamo
    Empleado "1" -- "*" Prestamo
    Prestamo "1" -- "*" Pago

    Repositorio <|.. EmpleadoDAO
    Repositorio <|.. ClienteDAO
    Repositorio <|.. PrestamoDAO
    Repositorio <|.. PagoDAO
    EmpleadoDAO ..> ConexionBD
    ClienteDAO ..> ConexionBD
    PrestamoDAO ..> ConexionBD
    PagoDAO ..> ConexionBD

    EmpleadoService --> Repositorio
    ClienteService --> Repositorio
    PrestamoService --> PrestamoDAO
    PrestamoService --> ClienteService
    PrestamoService --> EmpleadoService
    PagoService --> PagoDAO
    PagoService --> PrestamoService
    ReporteService --> PrestamoService
    ReporteService --> ClienteService
    EmpleadoService --> GestorArchivos
    ClienteService --> GestorArchivos
    PrestamoService --> GestorArchivos
    PagoService --> GestorArchivos

    MenuBase <|-- MenuPrincipal
    MenuBase <|-- MenuEmpleados
    MenuBase <|-- MenuClientes
    MenuBase <|-- MenuPrestamos
    MenuBase <|-- MenuPagos
    MenuBase <|-- MenuReportes
    MenuPrincipal o-- MenuBase
```

---

## 🧠 POO, SOLID y patrones aplicados

### Programación orientada a objetos
- **Herencia:** `Empleado` y `Cliente` heredan de la clase abstracta `Persona`. Todos los menús heredan de `MenuBase`.
- **Polimorfismo:** `getTipo()` y `toLineaArchivo()` se implementan diferente en cada hija de `Persona`. El `MenuPrincipal` guarda los submenús como `MenuBase` y llama `mostrar()` sin saber cuál es.
- **Encapsulamiento:** todos los atributos son `private` y se acceden con getters y setters.
- **Abstracción:** clases abstractas (`Persona`, `MenuBase`) e interfaces (`Repositorio<T>`, `CalculoInteres`).

### SOLID
- **S - Responsabilidad única:** cada clase hace una sola cosa. Los DAO solo hacen SQL, los Service solo la lógica, los Menu solo la consola y `GestorArchivos` solo los .txt.
- **O - Abierto/Cerrado:** para usar otra fórmula de interés se crea una clase nueva que implemente `CalculoInteres`, sin modificar `Prestamo`.
- **L - Sustitución de Liskov:** un `Empleado` o un `Cliente` se puede usar en cualquier lugar donde se espera una `Persona`.
- **I - Segregación de interfaces:** `Repositorio<T>` solo tiene los métodos que todos los DAO necesitan; lo específico (como `actualizarEstado`) queda en su DAO.
- **D - Inversión de dependencias:** `EmpleadoService` y `ClienteService` dependen de la interfaz `Repositorio<T>` y no de MySQL. Todas las dependencias se pasan por el constructor en `App`.

### Patrones de diseño
| Patrón | Dónde |
|---|---|
| **Singleton** | `ConexionBD`: una sola instancia que lee la configuración una vez. |
| **DAO** | `EmpleadoDAO`, `ClienteDAO`, `PrestamoDAO`, `PagoDAO` separan el SQL del resto del programa. |
| **Strategy** | `CalculoInteres` / `InteresSimple` para calcular el interés del préstamo. |
| **Template Method** | `MenuBase.mostrar()` tiene el ciclo del menú y cada submenú solo define sus opciones. |

### Manejo de excepciones
- `CrediYaException`: excepción base del sistema.
- `ValidacionException`: datos mal escritos (correo inválido, documento repetido, monto negativo...).
- `NoEncontradoException`: cuando se busca un id que no existe.
- Los errores de SQL y de archivos se envuelven en `CrediYaException` con un mensaje claro. El menú los atrapa y los muestra sin cerrar el programa.
- Se usa `try-with-resources` para cerrar conexiones, consultas y archivos automáticamente.

### Colecciones, lambdas y Stream API
- `List`, `Map`, `Set` y `Optional` en los DAO, servicios y reportes.
- En `ReporteService`: `filter`, `map`, `sorted`, `limit`, `anyMatch`, `mapToDouble().sum()`, `Collectors.groupingBy`, `Collectors.counting`, `Collectors.summingDouble` y `Collectors.toSet`.
- Un método `filtrarPrestamos(Predicate<Prestamo>)` recibe la condición como lambda y se reutiliza en varios reportes.

---

## 💻 Ejemplos de uso

**Menú principal**
```
==========================================
  CREDIYA S.A.S. - SISTEMA DE COBROS
==========================================
1. MODULO DE EMPLEADOS
2. MODULO DE CLIENTES
3. MODULO DE PRESTAMOS
4. MODULO DE PAGOS
5. MODULO DE REPORTES
0. Salir
Escoja una opcion:
```

**Crear un préstamo**
```
ID del cliente: 1
ID del empleado que lo otorga: 1
Monto a prestar: 1000000
Interes mensual (%): 2
Numero de cuotas (meses): 12
[OK] Prestamo creado con ID 4
  Monto prestado : $1.000.000,00
  Total a pagar  : $1.240.000,00
  Cuota mensual  : $103.333,33 (x12)
  Fecha final    : 2027-12-16
```

**Registrar un abono**
```
ID del prestamo: 4
Saldo pendiente actual: $1.240.000,00 | Cuota: $103.333,33
Valor del abono: 103333.33
[OK] Pago #4 registrado.
  Nuevo saldo: $1.136.666,67 | Estado: PENDIENTE
```

**Error controlado (abono mayor a la deuda)**
```
ID del prestamo: 2
Saldo pendiente actual: $490.000,00 | Cuota: $98.333,33
Valor del abono: 900000
[ERROR] El abono ($900.000,00) es mayor al saldo pendiente ($490.000,00)
```

**Reporte de clientes morosos**
```
[CLIENTE] ID: 2 | Maria Lopez | Doc: 1002002002 | maria.lopez@gmail.com | Tel: 3109876543
   -> Deuda total: $490.000,00
Total morosos: 1
```
