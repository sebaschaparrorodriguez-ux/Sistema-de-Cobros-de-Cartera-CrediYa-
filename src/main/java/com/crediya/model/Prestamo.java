package com.crediya.model;

import com.crediya.calculo.CalculoInteres;
import com.crediya.calculo.InteresSimple;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Representa un prestamo que CrediYa le da a un cliente.
 *
 * POR QUE EXISTE:
 *   Es la clase central del sistema. El negocio de CrediYa gira alrededor
 *   de los prestamos: se crean, se les calcula el interes, reciben pagos y
 *   cambian de estado. Esta clase guarda esos datos y sabe hacer sus propios
 *   calculos (total a pagar, cuota, si esta en mora, etc.).
 *
 * COMO FUNCIONA:
 *   - Los atributos que pide la Actividad 2 son: id, clienteId, monto,
 *     interesMensual, plazoMeses y estado ("Activo", "Pagado" o "Mora").
 *   - Ademas guarda empleadoId, fechaInicio y saldoPendiente, que los necesita
 *     el modulo de pagos de la Actividad 1. Asi la logica sigue siendo
 *     coherente con los pagos que ya estaban implementados.
 *   - El calculo del interes NO esta escrito aqui directamente, sino que se le
 *     pide a un objeto CalculoInteres (patron STRATEGY). Si mañana la empresa
 *     cambia la formula, se crea otra clase de calculo y esta no se toca.
 */
public class Prestamo {

    // =====================================================================
    // CONSTANTES DE ESTADO
    // Por que: la actividad pide que el estado sea un String. Para no escribir
    // "Activo" a mano en cada clase (y equivocarnos con una mayuscula),
    // usamos estas constantes en todos lados.
    // =====================================================================

    /** El cliente va al dia con sus cuotas (estado con el que nace el prestamo). */
    public static final String ACTIVO = "Activo";

    /** El prestamo ya se pago completo (saldo pendiente en 0). */
    public static final String PAGADO = "Pagado";

    /** El cliente esta atrasado: ha pagado menos de lo que deberia a la fecha. */
    public static final String MORA = "Mora";

    // =====================================================================
    // ATRIBUTOS QUE PIDE LA ACTIVIDAD 2
    // Todos son private (ENCAPSULAMIENTO): desde afuera solo se pueden leer o
    // cambiar con los getters y setters de abajo.
    // =====================================================================
    private int id;                 // identificador, lo asigna MySQL con AUTO_INCREMENT
    private int clienteId;          // cliente que pidio el prestamo
    private double monto;           // plata que se le presta al cliente
    private double interesMensual;  // porcentaje de interes que se cobra cada mes (ej: 2.5)
    private int plazoMeses;         // numero de meses para pagar
    private String estado;          // "Activo", "Pagado" o "Mora"

    // =====================================================================
    // ATRIBUTOS EXTRA (vienen de la Actividad 1)
    // Por que: el modulo de pagos necesita saber cuanto falta por pagar y desde
    // cuando corre el prestamo para calcular la mora y si esta vencido.
    // =====================================================================
    private int empleadoId;         // empleado que otorgo el prestamo
    private LocalDate fechaInicio;  // dia en que se creo el prestamo
    private double saldoPendiente;  // lo que le falta por pagar al cliente

    // Estrategia para calcular el interes. Por defecto usamos interes simple.
    private CalculoInteres calculoInteres = new InteresSimple();

    // =====================================================================
    // CONSTRUCTORES
    // Hay tres porque el prestamo se crea desde tres lugares diferentes.
    // =====================================================================

    /**
     * Constructor basico con exactamente los atributos que pide la actividad.
     *
     * Por que existe: es el constructor "oficial" de la Actividad 2 y los otros
     * dos constructores lo reutilizan con this(...) para no repetir codigo.
     *
     * Como funciona: guarda los datos, pone la fecha de hoy como fecha de inicio
     * y deja el saldo pendiente igual al total a pagar, porque todavia no se ha
     * hecho ningun abono.
     *
     * @param id             id del prestamo (0 si todavia no se ha guardado en la BD)
     * @param clienteId      id del cliente que pide el prestamo
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses para pagar
     * @param estado         "Activo", "Pagado" o "Mora"
     */
    public Prestamo(int id, int clienteId, double monto, double interesMensual, int plazoMeses, String estado) {
        this.id = id;
        this.clienteId = clienteId;
        this.monto = monto;
        this.interesMensual = interesMensual;
        this.plazoMeses = plazoMeses;
        this.estado = estado;
        this.fechaInicio = LocalDate.now();
        this.saldoPendiente = calcularTotalAPagar();
    }

    /**
     * Constructor para un prestamo NUEVO que se registra desde el menu.
     *
     * Por que existe: cuando el usuario crea un prestamo todavia no hay id (lo
     * genera MySQL) y siempre arranca en estado "Activo". Ademas hay que guardar
     * que empleado lo otorgo.
     *
     * @param clienteId      id del cliente
     * @param empleadoId     id del empleado que lo otorga
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses para pagar
     */
    public Prestamo(int clienteId, int empleadoId, double monto, double interesMensual, int plazoMeses) {
        this(0, clienteId, monto, interesMensual, plazoMeses, ACTIVO);
        this.empleadoId = empleadoId;
    }

    /**
     * Constructor completo: se usa cuando el prestamo se lee de la base de datos.
     *
     * Por que existe: al leer de MySQL ya tenemos todos los datos guardados
     * (incluida la fecha real de inicio y el saldo despues de los pagos), asi
     * que hay que reemplazar los valores por defecto del constructor basico.
     *
     * @param id             id del prestamo en la BD
     * @param clienteId      id del cliente
     * @param empleadoId     id del empleado que lo otorgo
     * @param monto          plata prestada
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses para pagar
     * @param fechaInicio    fecha en que se creo el prestamo
     * @param estado         estado guardado en la BD
     * @param saldoPendiente lo que falta por pagar segun la BD
     */
    public Prestamo(int id, int clienteId, int empleadoId, double monto, double interesMensual, int plazoMeses,
                    LocalDate fechaInicio, String estado, double saldoPendiente) {
        this(id, clienteId, monto, interesMensual, plazoMeses, estado);
        this.empleadoId = empleadoId;
        this.fechaInicio = fechaInicio;
        this.saldoPendiente = saldoPendiente;
    }

    // =====================================================================
    // CALCULOS DEL PRESTAMO
    // =====================================================================

    /**
     * Calcula el monto total que debe pagar el cliente (monto + intereses).
     *
     * Por que existe: lo pide la Actividad 2 y se usa para mostrar el total,
     * para saber el saldo inicial y para calcular cuanto se ha pagado.
     *
     * Como funciona: le pide el calculo a la estrategia de interes (InteresSimple),
     * que aplica la formula:
     *     total = monto + (monto * interesMensual/100 * plazoMeses)
     * Ejemplo: 500.000 al 2.5% por 6 meses -> 500.000 + 75.000 = 575.000
     *
     * @return el total a pagar con intereses, redondeado a 2 decimales
     */
    public double calcularTotalAPagar() {
        return calculoInteres.calcularMontoTotal(monto, interesMensual, plazoMeses);
    }

    /**
     * Calcula el valor de cada cuota mensual.
     *
     * Por que existe: el cliente necesita saber cuanto pagar cada mes y la
     * logica de mora la usa para saber cuanto deberia llevar pagado.
     *
     * Como funciona: divide el total a pagar entre el numero de meses.
     *
     * @return valor de una cuota, redondeado a 2 decimales
     */
    public double getValorCuota() {
        return calculoInteres.calcularCuota(monto, interesMensual, plazoMeses);
    }

    /**
     * Calcula cuanto ha pagado el cliente hasta ahora.
     *
     * Por que existe: no guardamos el total pagado en la BD, pero lo podemos
     * sacar con una resta, y lo necesita el calculo de mora.
     *
     * Como funciona: total a pagar - lo que todavia debe = lo que ya pago.
     *
     * @return total abonado hasta hoy
     */
    public double getTotalPagado() {
        return redondear(calcularTotalAPagar() - saldoPendiente);
    }

    /**
     * Fecha en la que el prestamo deberia estar totalmente pagado.
     *
     * Por que existe: se usa para saber si el prestamo esta VENCIDO.
     *
     * Como funciona: a la fecha de inicio le suma el plazo en meses.
     *
     * @return fecha final del prestamo
     */
    public LocalDate getFechaFin() {
        return fechaInicio.plusMonths(plazoMeses);
    }

    /**
     * Cuantas cuotas ya se deberian haber pagado a una fecha.
     *
     * Por que existe: es la base para saber si el cliente esta atrasado (mora).
     *
     * Como funciona: cuenta los meses completos entre la fecha de inicio y "hoy".
     * Si el prestamo empezo hace 3 meses, ya se deben 3 cuotas. Nunca devuelve
     * mas que el plazo total ni un numero negativo.
     *
     * @param hoy fecha contra la que se compara (normalmente LocalDate.now())
     * @return numero de cuotas que ya deberian estar pagadas
     */
    public int getCuotasVencidas(LocalDate hoy) {
        long meses = ChronoUnit.MONTHS.between(fechaInicio, hoy);
        if (meses < 0) {
            return 0; // la fecha de inicio esta en el futuro: no se debe nada aun
        }
        return (int) Math.min(meses, plazoMeses);
    }

    /**
     * Dice si el prestamo esta vencido.
     *
     * Por que existe: el modulo de reportes muestra los prestamos vencidos.
     *
     * Como funciona: esta vencido si ya paso la fecha final y todavia no se ha
     * pagado completo.
     *
     * @param hoy fecha contra la que se compara
     * @return true si esta vencido
     */
    public boolean estaVencido(LocalDate hoy) {
        return !estaPagado() && hoy.isAfter(getFechaFin());
    }

    /**
     * Dice si el cliente esta atrasado con este prestamo.
     *
     * Por que existe: con esto se decide si el estado debe ser "Mora" o "Activo"
     * (al iniciar el programa y despues de cada abono).
     *
     * Como funciona:
     *   1. Si ya esta pagado, no puede estar en mora.
     *   2. Calcula cuanto deberia llevar pagado: cuotas vencidas * valor de cuota.
     *   3. Si lo que ha pagado es menor, esta en mora.
     *   Se deja 1 peso de margen porque las cuotas se redondean a 2 decimales y
     *   la suma podria quedar unos centavos por debajo.
     *
     * @param hoy fecha contra la que se compara
     * @return true si el cliente esta atrasado
     */
    public boolean estaEnMora(LocalDate hoy) {
        if (estaPagado()) {
            return false;
        }
        double deberiaLlevarPagado = getCuotasVencidas(hoy) * getValorCuota();
        return getTotalPagado() < deberiaLlevarPagado - 1;
    }

    /**
     * Dice si el prestamo esta en estado "Pagado".
     *
     * Por que existe: esta pregunta se hace en muchos lugares (pagos, reportes,
     * mora) y asi no se repite la comparacion de textos en cada clase.
     *
     * @return true si el estado es "Pagado" (sin importar mayusculas)
     */
    public boolean estaPagado() {
        return PAGADO.equalsIgnoreCase(estado);
    }

    /**
     * Revisa que un texto sea un estado valido y lo devuelve bien escrito.
     *
     * Por que existe: el usuario puede escribir "activo", "ACTIVO" o " Activo ",
     * y en la BD alguien podria haber escrito el estado a mano. Con este metodo
     * el estado siempre queda escrito igual: "Activo", "Pagado" o "Mora".
     *
     * Como funciona: compara el texto (sin espacios) con cada estado valido
     * ignorando mayusculas. Si coincide con alguno devuelve ese estado.
     *
     * @param texto estado escrito por el usuario o leido de la BD
     * @return el estado bien escrito, o null si no es un estado valido
     */
    public static String normalizarEstado(String texto) {
        if (texto == null) {
            return null;
        }
        for (String valido : new String[]{ACTIVO, PAGADO, MORA}) {
            if (valido.equalsIgnoreCase(texto.trim())) {
                return valido;
            }
        }
        return null;
    }

    /**
     * Redondea un numero a 2 decimales.
     *
     * Por que existe: los double a veces quedan como 99999.99999 por como el
     * computador guarda los decimales. Para plata siempre queremos 2 decimales.
     *
     * Como funciona: multiplica por 100, redondea al entero mas cercano y vuelve
     * a dividir por 100. Ej: 1234.5678 -> 123456.78 -> 123457 -> 1234.57
     *
     * @param valor numero a redondear
     * @return el numero con 2 decimales
     */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /**
     * Convierte el prestamo en una linea de texto para prestamos.txt.
     *
     * Por que existe: el proyecto pide persistir tambien en archivos de texto.
     *
     * Como funciona: une todos los campos separados por punto y coma, en el
     * mismo orden que el encabezado del archivo.
     *
     * @return linea lista para escribir en el archivo
     */
    public String toLineaArchivo() {
        return id + ";" + clienteId + ";" + empleadoId + ";" + monto + ";" + interesMensual + ";" + plazoMeses + ";"
                + fechaInicio + ";" + estado + ";" + saldoPendiente;
    }

    // =====================================================================
    // GETTERS Y SETTERS
    // Por que: los atributos son private, asi que esta es la unica forma de
    // leerlos o cambiarlos desde otras clases (ENCAPSULAMIENTO).
    // =====================================================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public double getInteresMensual() {
        return interesMensual;
    }

    public void setInteresMensual(double interesMensual) {
        this.interesMensual = interesMensual;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(int plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public void setEmpleadoId(int empleadoId) {
        this.empleadoId = empleadoId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    // Se redondea al guardar para que el saldo nunca quede con mas de 2 decimales
    public void setSaldoPendiente(double saldoPendiente) {
        this.saldoPendiente = redondear(saldoPendiente);
    }

    /**
     * Permite cambiar la forma de calcular el interes (patron Strategy).
     *
     * Por que existe: si la empresa quiere usar otra formula (por ejemplo
     * interes compuesto) solo se crea otra clase que implemente CalculoInteres
     * y se pasa aqui, sin modificar esta clase.
     *
     * @param calculoInteres nueva estrategia de calculo
     */
    public void setCalculoInteres(CalculoInteres calculoInteres) {
        this.calculoInteres = calculoInteres;
    }

    /**
     * Texto que se muestra al imprimir el prestamo (lo pide la Actividad 2).
     *
     * Por que existe: sobrescribimos el toString() de Object para que al hacer
     * System.out.println(prestamo) salga la informacion del prestamo y no algo
     * como "Prestamo@1b6d3586".
     *
     * Como funciona: arma el texto con el mismo formato del ejemplo de la actividad:
     *   ID: 1 - Cliente: 5 - Monto: 500000.0 - Interés: 2.5% - Plazo: 6 meses - Total: 575000.0
     *
     * @return la informacion basica del prestamo con su total calculado
     */
    @Override
    public String toString() {
        return "ID: " + id
                + " - Cliente: " + clienteId
                + " - Monto: " + monto
                + " - Interés: " + interesMensual + "%"
                + " - Plazo: " + plazoMeses + " meses"
                + " - Total: " + calcularTotalAPagar();
    }

    /**
     * Version mas completa del toString para el detalle y los reportes.
     *
     * Por que existe: el toString() tiene que quedar igual al ejemplo de la
     * actividad, pero en los reportes tambien necesitamos ver la cuota, el
     * saldo, la fecha y el estado.
     *
     * Como funciona: toma el toString() normal y le agrega los demas datos.
     *
     * @return toda la informacion del prestamo
     */
    public String toStringDetallado() {
        return toString()
                + " - Empleado: " + empleadoId
                + " - Cuota: " + String.format("%,.2f", getValorCuota())
                + " - Saldo: " + String.format("%,.2f", saldoPendiente)
                + " - Inicio: " + fechaInicio
                + " - Estado: " + estado;
    }
}
