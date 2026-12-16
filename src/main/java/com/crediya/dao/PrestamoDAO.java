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
 */
public class PrestamoDAO implements Repositorio<Prestamo> {

    /**
     * Inserta el prestamo en la tabla prestamos de crediya_db.
     * Usa la clase ConexionBD (Singleton) para obtener la conexion.
     * Devuelve el id que MySQL le asigno al prestamo.
     */
    public int guardarPrestamoEnBD(Prestamo p) throws CrediYaException {
        String sql = "INSERT INTO prestamos (cliente_id, empleado_id, monto, interes_mensual, plazo_meses, "
                + "fecha_inicio, estado, saldo_pendiente) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // Pedimos la conexion al Singleton. try-with-resources la cierra sola al final.
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Reemplazamos cada ? con los datos del prestamo
            ps.setInt(1, p.getClienteId());
            ps.setInt(2, p.getEmpleadoId());
            ps.setDouble(3, p.getMonto());
            ps.setDouble(4, p.getInteresMensual());
            ps.setInt(5, p.getPlazoMeses());
            ps.setDate(6, Date.valueOf(p.getFechaInicio())); // LocalDate -> java.sql.Date
            ps.setString(7, p.getEstado());
            ps.setDouble(8, p.getSaldoPendiente());
            ps.executeUpdate();

            // Recuperamos el id generado con AUTO_INCREMENT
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

    // Metodo de la interfaz Repositorio: guarda usando guardarPrestamoEnBD
    @Override
    public int guardar(Prestamo p) throws CrediYaException {
        return guardarPrestamoEnBD(p);
    }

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
     * Cambia el estado de un prestamo ("Activo", "Pagado" o "Mora").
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

    // Convierte una fila de la tabla en un objeto Prestamo
    private Prestamo convertir(ResultSet rs) throws SQLException {
        // Si en la BD el estado quedo mal escrito (ej: "activo"), lo dejamos bien escrito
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
