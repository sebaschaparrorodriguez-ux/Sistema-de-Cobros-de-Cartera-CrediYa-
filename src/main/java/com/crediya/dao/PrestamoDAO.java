package com.crediya.dao;

import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
import com.crediya.model.EstadoPrestamo;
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
 * DAO de prestamos: consultas SQL de la tabla prestamos.
 */
public class PrestamoDAO implements Repositorio<Prestamo> {

    @Override
    public int guardar(Prestamo p) throws CrediYaException {
        String sql = "INSERT INTO prestamos (cliente_id, empleado_id, monto, interes, cuotas, fecha_inicio, estado, saldo_pendiente) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getClienteId());
            ps.setInt(2, p.getEmpleadoId());
            ps.setDouble(3, p.getMonto());
            ps.setDouble(4, p.getInteres());
            ps.setInt(5, p.getCuotas());
            ps.setDate(6, Date.valueOf(p.getFechaInicio())); // LocalDate -> java.sql.Date
            ps.setString(7, p.getEstado().name());
            ps.setDouble(8, p.getSaldoPendiente());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
            }
            throw new CrediYaException("No se obtuvo el id del prestamo guardado");
        } catch (SQLException ex) {
            throw new CrediYaException("Error guardando el prestamo: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Prestamo> listar() throws CrediYaException {
        String sql = "SELECT * FROM prestamos ORDER BY id";
        List<Prestamo> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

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
     * Cambia el estado de un prestamo (PENDIENTE o PAGADO).
     */
    public void actualizarEstado(int id, EstadoPrestamo estado) throws CrediYaException {
        String sql = "UPDATE prestamos SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new CrediYaException("Error actualizando el estado del prestamo: " + ex.getMessage(), ex);
        }
    }

    // Convierte una fila de la tabla en un objeto Prestamo
    private Prestamo convertir(ResultSet rs) throws SQLException {
        return new Prestamo(
                rs.getInt("id"),
                rs.getInt("cliente_id"),
                rs.getInt("empleado_id"),
                rs.getDouble("monto"),
                rs.getDouble("interes"),
                rs.getInt("cuotas"),
                rs.getDate("fecha_inicio").toLocalDate(), // java.sql.Date -> LocalDate
                EstadoPrestamo.valueOf(rs.getString("estado").trim().toUpperCase()),
                rs.getDouble("saldo_pendiente")
        );
    }
}
