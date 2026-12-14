package com.crediya.dao;

import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;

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
 * DAO de pagos: consultas SQL de la tabla pagos.
 */
public class PagoDAO implements Repositorio<Pago> {

    /**
     * Guarda solo el pago (sin tocar el prestamo).
     * Para registrar un abono completo se usa registrarAbono().
     */
    @Override
    public int guardar(Pago pago) throws CrediYaException {
        try (Connection con = ConexionBD.getInstancia().getConexion()) {
            return insertarPago(con, pago);
        } catch (SQLException ex) {
            throw new CrediYaException("Error guardando el pago: " + ex.getMessage(), ex);
        }
    }

    /**
     * Registra un abono usando una TRANSACCION:
     *   1. Guarda el pago en la tabla pagos.
     *   2. Actualiza el saldo y el estado del prestamo.
     * Si algo falla en el paso 2, se deshace el paso 1 (rollback),
     * asi nunca queda un pago guardado con el saldo sin actualizar.
     */
    public int registrarAbono(Pago pago, double nuevoSaldo, EstadoPrestamo nuevoEstado) throws CrediYaException {
        String sqlPrestamo = "UPDATE prestamos SET saldo_pendiente = ?, estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion()) {
            con.setAutoCommit(false); // empezamos la transaccion
            try {
                int idPago = insertarPago(con, pago);

                try (PreparedStatement ps = con.prepareStatement(sqlPrestamo)) {
                    ps.setDouble(1, nuevoSaldo);
                    ps.setString(2, nuevoEstado.name());
                    ps.setInt(3, pago.getPrestamoId());
                    ps.executeUpdate();
                }

                con.commit(); // todo salio bien, guardamos los cambios
                return idPago;
            } catch (SQLException ex) {
                con.rollback(); // algo fallo, deshacemos todo
                throw ex;
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error registrando el abono: " + ex.getMessage(), ex);
        }
    }

    // Inserta el pago usando una conexion que ya esta abierta
    private int insertarPago(Connection con, Pago pago) throws SQLException, CrediYaException {
        String sql = "INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pago.getPrestamoId());
            ps.setDate(2, Date.valueOf(pago.getFechaPago()));
            ps.setDouble(3, pago.getMonto());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    pago.setId(id);
                    return id;
                }
            }
        }
        throw new CrediYaException("No se obtuvo el id del pago guardado");
    }

    @Override
    public List<Pago> listar() throws CrediYaException {
        String sql = "SELECT * FROM pagos ORDER BY id";
        List<Pago> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error listando pagos: " + ex.getMessage(), ex);
        }
        return lista;
    }

    @Override
    public Optional<Pago> buscarPorId(int id) throws CrediYaException {
        String sql = "SELECT * FROM pagos WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(convertir(rs));
                }
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error buscando el pago: " + ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    // Convierte una fila de la tabla en un objeto Pago
    private Pago convertir(ResultSet rs) throws SQLException {
        return new Pago(
                rs.getInt("id"),
                rs.getInt("prestamo_id"),
                rs.getDate("fecha_pago").toLocalDate(),
                rs.getDouble("monto")
        );
    }
}
