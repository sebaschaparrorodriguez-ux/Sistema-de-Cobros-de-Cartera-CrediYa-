package com.crediya.service;

import com.crediya.archivo.GestorArchivos;
import com.crediya.dao.PrestamoDAO;
import com.crediya.exception.CrediYaException;
import com.crediya.exception.DatoInvalidoException;
import com.crediya.exception.NoEncontradoException;
import com.crediya.model.Prestamo;

import java.time.LocalDate;
import java.util.List;

/**
 * Logica del modulo de prestamos.
 *
 * POR QUE EXISTE:
 *   Los prestamos viven en tres lugares a la vez: en memoria (GestorPrestamos),
 *   en MySQL (PrestamoDAO) y en el archivo prestamos.txt (GestorArchivos).
 *   Esta clase es la que coordina los tres para que siempre esten iguales, y
 *   ademas aplica las reglas del negocio (que exista el cliente, que el
 *   interes sea valido, cuando un prestamo entra en mora, etc.).
 *   Asi el menu no tiene que saber nada de memoria, BD ni archivos.
 *
 * COMO FUNCIONA:
 *   Recibe lo que necesita por el constructor (inyeccion de dependencias)
 *   y cada metodo usa esas piezas en el orden correcto.
 */
public class PrestamoService {

    // Nombre del archivo y su primera linea (nombres de las columnas)
    private static final String ARCHIVO = "prestamos.txt";
    private static final String ENCABEZADO = "id;cliente_id;empleado_id;monto;interes_mensual;plazo_meses;fecha_inicio;estado;saldo_pendiente";

    private final PrestamoDAO prestamoDAO;          // acceso a MySQL
    private final GestorPrestamos gestor;           // lista en memoria
    private final ClienteService clienteService;    // para validar que el cliente exista
    private final EmpleadoService empleadoService;  // para validar que el empleado exista
    private final GestorArchivos archivos;          // para escribir prestamos.txt

    /**
     * Recibe todas las dependencias desde App.
     * Por que por constructor: asi esta clase no crea sus propios objetos y es
     * facil cambiar cualquier pieza (principio de Inversion de Dependencias).
     */
    public PrestamoService(PrestamoDAO prestamoDAO, GestorPrestamos gestor, ClienteService clienteService,
                           EmpleadoService empleadoService, GestorArchivos archivos) {
        this.prestamoDAO = prestamoDAO;
        this.gestor = gestor;
        this.clienteService = clienteService;
        this.empleadoService = empleadoService;
        this.archivos = archivos;
    }

    /**
     * Carga en memoria (GestorPrestamos) los prestamos que hay en la BD.
     *
     * Por que existe: los pagos cambian el saldo y el estado directamente en
     * MySQL, asi que la lista en memoria podria quedar desactualizada. Antes de
     * listar o buscar se vuelve a cargar para mostrar siempre datos reales.
     *
     * @throws CrediYaException si falla la consulta a la BD
     */
    public void cargarDesdeBD() throws CrediYaException {
        gestor.cargar(prestamoDAO.listar());
    }

    /**
     * Crea un prestamo nuevo y lo guarda en memoria, en MySQL y en el archivo.
     *
     * Por que existe: es la opcion "Registrar prestamo" del menu y une los
     * puntos 2 y 3 de la Actividad 2 (registrarPrestamo + guardarPrestamoEnBD).
     *
     * Como funciona:
     *   1. Revisa que el cliente y el empleado existan (si no, NoEncontradoException).
     *      Por que: la BD no deja guardar un prestamo con un cliente inexistente
     *      (llave foranea), y es mejor avisar con un mensaje claro.
     *   2. Revisa que el interes este entre 0 y 100.
     *   3. Crea el objeto Prestamo (nace en estado "Activo").
     *   4. Lo registra en el GestorPrestamos, que valida monto y plazo > 0
     *      (si no, DatoInvalidoException) y lo agrega al ArrayList.
     *   5. Lo guarda en MySQL con guardarPrestamoEnBD() (ahi recibe su id).
     *   6. Actualiza prestamos.txt.
     *
     * @param clienteId      id del cliente
     * @param empleadoId     id del empleado que lo otorga
     * @param monto          plata a prestar
     * @param interesMensual porcentaje de interes mensual
     * @param plazoMeses     numero de meses
     * @return el prestamo creado, ya con su id
     * @throws CrediYaException si algun dato no es valido o falla la BD
     */
    public Prestamo crear(int clienteId, int empleadoId, double monto, double interesMensual, int plazoMeses)
            throws CrediYaException {
        // 1. Cliente y empleado deben existir
        clienteService.buscar(clienteId);
        empleadoService.buscar(empleadoId);

        // 2. Un interes negativo o mayor a 100% no tiene sentido
        if (interesMensual < 0 || interesMensual > 100) {
            throw new DatoInvalidoException("El interes mensual debe estar entre 0 y 100");
        }

        // 3. Creamos el objeto
        Prestamo prestamo = new Prestamo(clienteId, empleadoId, monto, interesMensual, plazoMeses);

        // 4. Validacion y registro en la lista en memoria
        cargarDesdeBD();
        gestor.registrarPrestamo(prestamo);

        // 5. Persistencia en la base de datos
        prestamoDAO.guardarPrestamoEnBD(prestamo);

        // 6. Persistencia en el archivo
        exportarArchivo();
        return prestamo;
    }

    /**
     * Devuelve todos los prestamos (desde la memoria, recien cargada de la BD).
     *
     * @return lista con todos los prestamos
     * @throws CrediYaException si falla la BD
     */
    public List<Prestamo> listar() throws CrediYaException {
        cargarDesdeBD();
        return gestor.getPrestamos();
    }

    /**
     * Imprime todos los prestamos con su total usando listarPrestamos() del gestor.
     *
     * Por que existe: el menu "Listar prestamos" usa directamente el metodo
     * listarPrestamos() que pide la Actividad 2, pero antes hay que cargar los
     * datos de la BD.
     *
     * @throws CrediYaException si falla la BD
     */
    public void imprimirPrestamos() throws CrediYaException {
        cargarDesdeBD();
        gestor.listarPrestamos();
    }

    /**
     * Busca los prestamos que tengan un estado ("Activo", "Pagado" o "Mora").
     *
     * Por que existe: conecta la opcion del menu y los reportes con el metodo
     * buscarPorEstado() del GestorPrestamos (que usa Stream API).
     *
     * Como funciona:
     *   1. Revisa que el estado escrito sea uno de los tres validos.
     *      Por que: si el usuario escribe "xyz" es mejor avisarle que el estado
     *      no existe en vez de mostrarle una lista vacia sin explicacion.
     *   2. Carga los prestamos de la BD en memoria.
     *   3. Le pide al gestor que filtre.
     *
     * @param estado estado a buscar (no importan las mayusculas)
     * @return prestamos en ese estado
     * @throws CrediYaException si el estado no es valido o falla la BD
     */
    public List<Prestamo> buscarPorEstado(String estado) throws CrediYaException {
        if (Prestamo.normalizarEstado(estado) == null) {
            throw new DatoInvalidoException("Estado no valido: '" + estado + "'. Use Activo, Pagado o Mora");
        }
        cargarDesdeBD();
        return gestor.buscarPorEstado(estado);
    }

    /**
     * Busca un prestamo por id directamente en la BD.
     *
     * Por que en la BD y no en memoria: se usa justo antes de abonar o de
     * cambiar el estado, y ahi necesitamos el saldo mas reciente.
     *
     * @param id id del prestamo
     * @return el prestamo encontrado
     * @throws CrediYaException si no existe (NoEncontradoException) o falla la BD
     */
    public Prestamo buscar(int id) throws CrediYaException {
        // orElseThrow: si el Optional viene vacio, lanza la excepcion de la lambda
        return prestamoDAO.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe un prestamo con id " + id));
    }

    /**
     * Devuelve los prestamos de un cliente.
     *
     * Por que existe: el modulo de clientes pide "consultar prestamos asociados".
     *
     * Como funciona: valida que el cliente exista y despues filtra todos los
     * prestamos con un Stream y una lambda, dejando solo los de ese cliente.
     *
     * @param clienteId id del cliente
     * @return prestamos del cliente (vacia si no tiene)
     * @throws CrediYaException si el cliente no existe o falla la BD
     */
    public List<Prestamo> listarPorCliente(int clienteId) throws CrediYaException {
        clienteService.buscar(clienteId);
        return listar().stream()
                .filter(p -> p.getClienteId() == clienteId)
                .toList();
    }

    /**
     * Cambia el estado de un prestamo a mano.
     *
     * Por que existe: el enunciado pide poder cambiar el estado. Normalmente
     * el estado cambia solo (con los pagos o al iniciar el programa), pero esta
     * opcion sirve para corregir errores.
     *
     * Como funciona:
     *   1. Revisa que el estado nuevo sea valido y lo deja bien escrito.
     *   2. Busca el prestamo (si no existe, NoEncontradoException).
     *   3. Si ya tiene ese estado, avisa (no tiene sentido "cambiarlo" igual).
     *   4. Si ya no debe nada (saldo 0) solo puede estar "Pagado".
     *      Por que: un prestamo "Activo" con saldo 0 quedaria trabado, porque
     *      no acepta abonos (no se puede abonar mas de lo que se debe).
     *   5. Actualiza la BD y el archivo.
     *
     * @param prestamoId  id del prestamo
     * @param nuevoEstado estado nuevo ("Activo", "Pagado" o "Mora")
     * @throws CrediYaException si el estado no es valido, el cambio no se
     *                          permite o falla la BD
     */
    public void cambiarEstado(int prestamoId, String nuevoEstado) throws CrediYaException {
        // 1. Validar y normalizar el estado
        String estado = Prestamo.normalizarEstado(nuevoEstado);
        if (estado == null) {
            throw new DatoInvalidoException("Estado no valido: '" + nuevoEstado + "'. Use Activo, Pagado o Mora");
        }

        // 2 y 3. El prestamo debe existir y tener otro estado
        Prestamo prestamo = buscar(prestamoId);
        if (prestamo.getEstado().equals(estado)) {
            throw new DatoInvalidoException("El prestamo ya esta en estado " + estado);
        }

        // 4. Sin saldo pendiente solo puede quedar Pagado
        if (!estado.equals(Prestamo.PAGADO) && prestamo.getSaldoPendiente() <= 0) {
            throw new DatoInvalidoException("El prestamo no tiene saldo pendiente, solo puede estar Pagado");
        }

        // 5. Guardar el cambio
        prestamoDAO.actualizarEstado(prestamoId, estado);
        exportarArchivo();
    }

    /**
     * Revisa los prestamos no pagados y les pone "Mora" o "Activo" segun corresponda.
     *
     * Por que existe: la mora depende de la FECHA. Un prestamo que hoy esta al
     * dia puede quedar atrasado el proximo mes aunque nadie toque el sistema.
     * Por eso App llama este metodo cada vez que arranca el programa.
     *
     * Como funciona:
     *   1. Recorre los prestamos.
     *   2. Salta los que ya estan pagados.
     *   3. Con estaEnMora() calcula cual deberia ser el estado.
     *   4. Solo si el estado cambio, lo actualiza en la BD (asi no se hacen
     *      UPDATE innecesarios).
     *   5. Si hubo cambios, reescribe prestamos.txt.
     *
     * @return cuantos prestamos cambiaron de estado
     * @throws CrediYaException si falla la BD
     */
    public int actualizarEstadosMora() throws CrediYaException {
        LocalDate hoy = LocalDate.now();
        int cambios = 0;
        for (Prestamo p : listar()) {
            if (p.estaPagado()) {
                continue; // un prestamo pagado no puede estar en mora
            }
            String estadoCorrecto = p.estaEnMora(hoy) ? Prestamo.MORA : Prestamo.ACTIVO;
            if (!estadoCorrecto.equals(p.getEstado())) {
                prestamoDAO.actualizarEstado(p.getId(), estadoCorrecto);
                cambios++;
            }
        }
        if (cambios > 0) {
            exportarArchivo();
        }
        return cambios;
    }

    /**
     * Escribe todos los prestamos de la BD en prestamos.txt.
     *
     * Por que existe: el enunciado pide persistir en archivo ademas de la BD.
     * Se llama despues de cada cambio para que el archivo quede igual a MySQL.
     *
     * Como funciona: trae los prestamos, convierte cada uno en una linea con
     * map(Prestamo::toLineaArchivo) (referencia a metodo) y se las pasa al
     * GestorArchivos para que escriba el archivo.
     *
     * @throws CrediYaException si falla la BD o el archivo
     */
    public void exportarArchivo() throws CrediYaException {
        List<String> lineas = prestamoDAO.listar().stream()
                .map(Prestamo::toLineaArchivo)
                .toList();
        archivos.guardar(ARCHIVO, ENCABEZADO, lineas);
    }
}
