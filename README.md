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
11. [Actividad 2: Gestión de préstamos e intereses](#-actividad-2-gestión-de-préstamos-e-intereses)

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
    ├── model/                   -> clases del negocio (Persona, Empleado, Cliente, Prestamo, Pago, Rol)
    ├── calculo/                 -> cálculo de intereses (patrón Strategy)
    ├── db/                      -> conexión a MySQL (patrón Singleton)
    ├── dao/                     -> consultas SQL de cada tabla (patrón DAO)
    ├── archivo/                 -> lectura y escritura de los .txt
    ├── service/                 -> lógica del negocio, GestorPrestamos y reportes (lambdas y streams)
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
| **Préstamos** | Registrar préstamos asociando un cliente y un empleado. Calcula solo el total con interés y la cuota mensual. Listar con el total calculado, buscar por estado (Activo / Pagado / Mora), ver detalle y cambiar el estado. |
| **Pagos** | Registrar abonos, actualizar el saldo pendiente y el estado, y ver el historial de pagos. |
| **Reportes** | Préstamos activos, vencidos, pagados, en mora, clientes morosos, resumen de cartera, préstamos por empleado, top de deudas y exportar/ver los archivos .txt. Todo con **lambdas y Stream API**. |

---

## 📐 Reglas de negocio

**Interés:** se usa **interés simple mensual**. El campo `interesMensual` es el porcentaje que se cobra cada mes y `plazoMeses` el número de meses.

```
total a pagar = monto + (monto × interesMensual / 100 × plazoMeses)
cuota mensual = total a pagar / plazoMeses
```

Ejemplo: $500.000 al 2,5% mensual a 6 meses → intereses $75.000 → total **$575.000** → cuota **$95.833,33**.

**Estados del préstamo:**

| Estado | Cuándo |
|---|---|
| `Activo` | El cliente va al día con sus cuotas. Es el estado con el que se crea el préstamo. |
| `Mora` | El cliente ha pagado menos de lo que debería según las cuotas que ya pasaron. Ej: si el préstamo empezó hace 4 meses ya debería llevar 4 cuotas pagadas. |
| `Pagado` | El saldo pendiente llegó a 0. |

Al iniciar el programa se revisan todos los préstamos y se pasan a `Mora` o `Activo` según corresponda.

**Pagos:**
- Se puede abonar a préstamos en estado `Activo` o `Mora`, pero no a uno `Pagado`.
- El abono no puede ser mayor al saldo pendiente.
- Después del abono el estado se actualiza solo: `Pagado` si el saldo llega a 0, `Mora` si sigue atrasado o `Activo` si se puso al día.
- El pago y la actualización del saldo se hacen en una **transacción**: si algo falla, no se guarda nada.

**Préstamo vencido:** ya pasó la fecha final (fecha de inicio + plazo en meses) y no está pagado.

**Cliente moroso:** tiene al menos un préstamo en estado `Mora`.

**Validaciones:** el documento no se puede repetir, el documento y el teléfono solo aceptan números, el correo debe tener formato válido y los montos deben ser mayores que cero.

---

## 🗄 Base de datos

Se partió del script guía del enunciado y se le hicieron estos **ajustes**:

1. Se agregó la columna `saldo_pendiente` en `prestamos`, para saber cuánto falta por pagar sin tener que sumar todos los pagos cada vez.
2. `documento` es `UNIQUE` en `empleados` y `clientes` para no registrar dos veces a la misma persona.
3. Los campos obligatorios quedaron como `NOT NULL`.
4. El `estado` del préstamo tiene por defecto `'Activo'`.
5. Se agregaron datos de prueba (3 empleados, 3 clientes, 3 préstamos y 3 pagos).
6. **Actividad 2:** siguiendo el script base de la actividad, en `prestamos` las columnas quedaron como `interes_mensual` y `plazo_meses`, y el estado puede ser `'Activo'`, `'Pagado'` o `'Mora'`. Se dejaron `empleado_id`, `fecha_inicio` y `saldo_pendiente` porque los necesita el módulo de pagos.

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
        decimal interes_mensual
        int plazo_meses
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
    class Prestamo {
        +String ACTIVO$
        +String PAGADO$
        +String MORA$
        -int id
        -int clienteId
        -double monto
        -double interesMensual
        -int plazoMeses
        -String estado
        -int empleadoId
        -LocalDate fechaInicio
        -double saldoPendiente
        +calcularTotalAPagar() double
        +getValorCuota() double
        +estaVencido(LocalDate) boolean
        +estaEnMora(LocalDate) boolean
        +toString() String
    }
    class GestorPrestamos {
        -List~Prestamo~ prestamos
        +registrarPrestamo(Prestamo)
        +listarPrestamos()
        +buscarPorEstado(String) List~Prestamo~
    }
    class DatoInvalidoException
    class CrediYaException
    class Pago {
        -int id
        -int prestamoId
        -LocalDate fechaPago
        -double monto
    }
    class CalculoInteres {
        <<interface>>
        +calcularMontoTotal(monto, interesMensual, plazoMeses) double
        +calcularCuota(monto, interesMensual, plazoMeses) double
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
        +guardarPrestamoEnBD(Prestamo) int
        +actualizarEstado(int, String)
    }
    class PagoDAO {
        +registrarAbono(Pago, double, String) int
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
    Prestamo --> CalculoInteres
    GestorPrestamos o-- Prestamo
    GestorPrestamos ..> DatoInvalidoException
    CrediYaException <|-- DatoInvalidoException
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
    PrestamoService --> GestorPrestamos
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
- `DatoInvalidoException`: datos mal escritos (monto o plazo en 0 o negativo, correo inválido, documento repetido, estado que no existe...).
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

**Registrar un préstamo**
```
=== REGISTRO DE PRÉSTAMOS ===
ID del cliente: 5
ID del empleado que lo otorga: 1
Monto a prestar: 500000
Interes mensual (%): 2.5
Plazo (meses): 6
Préstamo registrado correctamente.
ID: 4 - Cliente: 5 - Monto: 500000.0 - Interés: 2.5% - Plazo: 6 meses - Total: 575000.0
  Cuota mensual: $95.833,33 (x6) | Fecha final: 2027-06-16
```

**Registrar un abono**
```
ID del prestamo: 4
Saldo pendiente actual: $575.000,00 | Cuota: $95.833,33
Valor del abono: 95833.33
[OK] Pago #4 registrado.
  Nuevo saldo: $479.166,67 | Estado: Activo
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
   -> Deuda total: $391.666,67
Total morosos: 1
```

---

## 🆕 Actividad 2: Gestión de préstamos e intereses

En la segunda actividad se pidió agregar la gestión de préstamos con cálculo de intereses mensuales. Esta tabla muestra dónde está cada punto:

| Requisito | Dónde está |
|---|---|
| **1. Clase `Prestamo`** con `id`, `clienteId`, `monto`, `interesMensual`, `plazoMeses` y `estado` (String: "Activo", "Pagado", "Mora") | [`model/Prestamo.java`](src/main/java/com/crediya/model/Prestamo.java) |
| Constructores | `Prestamo(id, clienteId, monto, interesMensual, plazoMeses, estado)` y dos más (para crear desde el menú y para leer desde la BD) |
| Getters y setters encapsulados | Todos los atributos son `private` con su getter y setter |
| `calcularTotalAPagar()` | `total = monto + (monto * interesMensual/100 * plazoMeses)` (lo calcula `InteresSimple`) |
| `toString()` sobrescrito | `ID: 1 - Cliente: 5 - Monto: 500000.0 - Interés: 2.5% - Plazo: 6 meses - Total: 575000.0` |
| **2. Clase `GestorPrestamos`** con un `ArrayList<Prestamo>` | [`service/GestorPrestamos.java`](src/main/java/com/crediya/service/GestorPrestamos.java) |
| `registrarPrestamo(Prestamo p)` valida monto y plazo > 0 | Si no, lanza [`DatoInvalidoException`](src/main/java/com/crediya/exception/DatoInvalidoException.java) (excepción personalizada) |
| `listarPrestamos()` | Muestra en consola todos los préstamos con su total calculado |
| **3. `guardarPrestamoEnBD(Prestamo p)`** | [`dao/PrestamoDAO.java`](src/main/java/com/crediya/dao/PrestamoDAO.java): hace el `INSERT` en la tabla `prestamos` de `crediya_db` usando `ConexionBD.getInstancia()` (Singleton) |
| Script de la tabla | [`sql/crediya_db.sql`](sql/crediya_db.sql) con `interes_mensual` y `plazo_meses` |
| **4. `buscarPorEstado(String estado)`** con Stream API y lambdas | `GestorPrestamos`: `prestamos.stream().filter(p -> p.getEstado() != null && p.getEstado().equalsIgnoreCase(estado)).toList()` |

**Cómo se conecta con lo que ya existía:** `PrestamoService` carga los préstamos de MySQL en el `GestorPrestamos`. Al registrar uno nuevo, primero lo valida y lo agrega a la lista con `registrarPrestamo`, después lo guarda en MySQL con `guardarPrestamoEnBD` y por último actualiza `prestamos.txt`. Los pagos siguen funcionando igual y ahora actualizan el estado a `Activo`, `Mora` o `Pagado`.

**Ejecución en el programa** (menú *Préstamos*):

```
=== REGISTRO DE PRÉSTAMOS ===
Préstamo registrado correctamente.

=== LISTADO DE PRÉSTAMOS ===
ID: 1 - Cliente: 1 - Monto: 1000000.0 - Interés: 2.0% - Plazo: 12 meses - Total: 1240000.0
ID: 2 - Cliente: 2 - Monto: 500000.0 - Interés: 3.0% - Plazo: 6 meses - Total: 590000.0
ID: 3 - Cliente: 3 - Monto: 300000.0 - Interés: 2.0% - Plazo: 3 meses - Total: 318000.0
ID: 4 - Cliente: 5 - Monto: 500000.0 - Interés: 2.5% - Plazo: 6 meses - Total: 575000.0

=== PRÉSTAMOS EN ESTADO 'Activo' ===
Préstamo ID 1 - Estado: Activo
Préstamo ID 4 - Estado: Activo
```

**Validación con la excepción personalizada:**
```
Monto a prestar: -100
[ERROR] El monto debe ser mayor que 0 (se escribio -100.0)

Plazo (meses): 0
[ERROR] El plazo debe ser mayor que 0 (se escribio 0)
```
