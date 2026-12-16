package com.crediya.dao;

import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
import com.crediya.model.Prestamo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de prestamos: consultas SQL de la tabla prestamos (base de datos crediya_db).
 *
 * POR QUE EXISTE:
 *   Toda la comunicacion entre Java y la tabla prestamos pasa por aqui.
 *   Aqui esta el metodo guardarPrestamoEnBD() que pide la Actividad 2.
 *
 * COMO FUNCIONA:
 *   - Conexion por ConexionBD (Singleton).
 *   - PreparedStatement con "?" para evitar inyeccion SQL.
 *   - try-with-resources para cerrar conexiones automaticamente.
 *   - Las fechas se convierten entre LocalDate (Java) y java.sql.Date (MySQL).
 */
public class PrestamoDAO implements Repositorio<Prestamo> {

    /**
     * Inserta el prestamo en la tabla prestamos de crediya_db. (ACTIVIDAD 2, punto 3)
     *
     * Por que existe: la Actividad 2 pide un metodo con este nombre que guarde el
     * prestamo en la base de datos usando la clase ConexionBD ya implementada.
     *
     * Como funciona:
     *   1. Pide la conexion al Singleton: ConexionBD.getInstancia().getConexion().
     *   2. Prepara el INSERT con un ? por cada columna.
     *   3. Reemplaza cada ? con los datos del prestamo (la fecha se convierte
     *      de LocalDate a java.sql.Date porque JDBC trabaja con ese tipo).
     *   4. Ejecuta el INSERT.
     *   5. Lee el id que MySQL genero con AUTO_INCREMENT y se lo asigna al
     *      objeto, asi el prestamo en memoria queda con el mismo id que en la BD.
     *
     * @param p prestamo a guardar (ya validado por GestorPrestamos)
     * @return id que MySQL le asigno al prestamo
     * @throws CrediYaException si falla la conexion o el INSERT
     *                          (por ejemplo si el cliente no existe en la BD)
     */
    public int guardarPrestamoEnBD(Prestamo p) throws CrediYaException {
        String sql = "INSERT INTO prestamos (cliente_id, empleado_id, monto, interes_mensual, plazo_meses, "
                + "fecha_inicio, estado, saldo_pendiente) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // 1. Pedimos la conexion al Singleton. try-with-resources la cierra sola al final.
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // 3. Reemplazamos cada ? con los datos del prestamo (mismo orden del INSERT)
            ps.setInt(1, p.getClienteId());
            ps.setInt(2, p.getEmpleadoId());
            ps.setDouble(3, p.getMonto());
            ps.setDouble(4, p.getInteresMensual());
            ps.setInt(5, p.getPlazoMeses());
            ps.setDate(6, Date.valueOf(p.getFechaInicio())); // LocalDate -> java.sql.Date
            ps.setString(7, p.getEstado());
            ps.setDouble(8, p.getSaldoPendiente());

            // 4. Ejecutamos el INSERT
            ps.executeUpdate();

            // 5. Recuperamos el id generado con AUTO_INCREMENT
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
            }
            throw new CrediYaException("No se obtuvo el id del prestamo guardado");
        } catch (SQLException ex) {
            throw new CrediYaException("Error guardando el prestamo en la BD: " + ex.getMessage(), ex);
        }
    }

    /**
     * Metodo de la interfaz Repositorio.
     *
     * Por que existe: PrestamoDAO implementa Repositorio<Prestamo>, que obliga a
     * tener guardar(). Para no repetir el INSERT, simplemente llama a
     * guardarPrestamoEnBD().
     */
    @Override
    public int guardar(Prestamo p) throws CrediYaException {
        return guardarPrestamoEnBD(p);
    }

    /**
     * Trae todos los prestamos de la BD ordenados por id.
     *
     * Por que existe: PrestamoService lo usa para cargar los prestamos en la
     * lista en memoria del GestorPrestamos y para escribir prestamos.txt.
     *
     * @return lista de prestamos
     * @throws CrediYaException si falla la consulta
     */
    @Override
    public List<Prestamo> listar() throws CrediYaException {
        String sql = "SELECT * FROM prestamos ORDER BY id";
        List<Prestamo> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Cada fila de la tabla se convierte en un objeto Prestamo
            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error listando prestamos: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /**
     * Busca un prestamo por su id.
     *
     * Por que se consulta directo a la BD (y no a la lista en memoria): los
     * pagos cambian el saldo en la BD, asi que para abonar o ver el detalle
     * siempre queremos el dato mas reciente.
     *
     * @param id id del prestamo
     * @return Optional con el prestamo, o vacio si no existe
     * @throws CrediYaException si falla la consulta
     */
    @Override
    public Optional<Prestamo> buscarPorId(int id) throws CrediYaException {
        String sql = "SELECT * FROM prestamos WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(convertir(rs));
                }
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error buscando el prestamo: " + ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    /**
     * Cambia el estado de un prestamo en la BD ("Activo", "Pagado" o "Mora").
     *
     * Por que existe: se usa cuando el usuario cambia el estado a mano desde el
     * menu y cuando al iniciar el programa se detecta que un prestamo entro en
     * mora o se puso al dia.
     *
     * @param id     id del prestamo
     * @param estado nuevo estado (ya validado)
     * @throws CrediYaException si falla el UPDATE
     */
    public void actualizarEstado(int id, String estado) throws CrediYaException {
        String sql = "UPDATE prestamos SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new CrediYaException("Error actualizando el estado del prestamo: " + ex.getMessage(), ex);
        }
    }

    /**
     * Convierte la fila actual del ResultSet en un objeto Prestamo.
     *
     * Por que existe: listar() y buscarPorId() hacen la misma conversion.
     *
     * Como funciona: lee cada columna por su nombre y usa el constructor
     * completo de Prestamo. El estado se "normaliza" (ej: "activo" -> "Activo")
     * por si en la BD alguien lo escribio a mano con otras mayusculas; si no es
     * un estado conocido se deja tal cual para no perder el dato.
     */
    private Prestamo convertir(ResultSet rs) throws SQLException {
        String estado = rs.getString("estado");
        String estadoNormalizado = Prestamo.normalizarEstado(estado);

        return new Prestamo(
                rs.getInt("id"),
                rs.getInt("cliente_id"),
                rs.getInt("empleado_id"),
                rs.getDouble("monto"),
                rs.getDouble("interes_mensual"),
                rs.getInt("plazo_meses"),
                rs.getDate("fecha_inicio").toLocalDate(), // java.sql.Date -> LocalDate
                estadoNormalizado != null ? estadoNormalizado : estado,
                rs.getDouble("saldo_pendiente")
        );
    }
}
