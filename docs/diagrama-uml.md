# Diagrama UML de clases - CrediYa

Diagrama de las clases principales del sistema. GitHub lo dibuja automaticamente.

**Como leerlo:**
- `<|--` herencia (ej: Empleado hereda de Persona)
- `<|..` implementa una interfaz
- `-->` usa / depende de
- `o--` agregacion (el menu principal contiene los submenus)
- `-` privado, `+` publico, `#` protegido, `*` abstracto, `$` estatico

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
