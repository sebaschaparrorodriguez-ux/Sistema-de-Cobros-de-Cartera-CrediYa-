package com.crediya.dao;

import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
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
 *
 * POR QUE EXISTE:
 *   Guarda los abonos y los consulta para el historial. Lo mas importante es
 *   registrarAbono(), que guarda el pago y actualiza el prestamo al mismo tiempo.
 *
 * COMO FUNCIONA:
 *   Igual que los demas DAO (ConexionBD, PreparedStatement, try-with-resources),
 *   y ademas usa una TRANSACCION para que el pago y el saldo nunca queden
 *   desincronizados.
 */
public class PagoDAO implements Repositorio<Pago> {

    /**
     * Guarda solo el pago, sin tocar el prestamo.
     *
     * Por que existe: lo exige la interfaz Repositorio. Para registrar un abono
     * del dia a dia se usa registrarAbono(), que tambien actualiza el saldo.
     *
     * @param pago pago a guardar
     * @return id asignado por MySQL
     * @throws CrediYaException si falla el INSERT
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
     * Registra un abono completo usando una TRANSACCION.
     *
     * Por que una transaccion: registrar un abono son DOS cambios en la BD
     * (insertar el pago y actualizar el saldo del prestamo). Si se guardara el
     * pago pero fallara la actualizacion del saldo, el cliente quedaria debiendo
     * plata que ya pago. Con la transaccion o se guardan los dos o ninguno.
     *
     * Como funciona:
     *   1. setAutoCommit(false): MySQL deja de guardar cada cambio al instante.
     *   2. Inserta el pago en la tabla pagos.
     *   3. Actualiza saldo_pendiente y estado en la tabla prestamos.
     *   4. commit(): si los dos pasos salieron bien, se guardan de verdad.
     *   5. rollback(): si algo fallo, se deshacen los cambios de la transaccion.
     *
     * @param pago        pago a registrar
     * @param nuevoSaldo  saldo que queda despues del abono
     * @param nuevoEstado estado que queda despues del abono ("Activo", "Mora" o "Pagado")
     * @return id del pago guardado
     * @throws CrediYaException si falla la BD (y en ese caso no se guarda nada)
     */
    public int registrarAbono(Pago pago, double nuevoSaldo, String nuevoEstado) throws CrediYaException {
        String sqlPrestamo = "UPDATE prestamos SET saldo_pendiente = ?, estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion()) {
            con.setAutoCommit(false); // 1. empezamos la transaccion
            try {
                // 2. Guardamos el pago
                int idPago = insertarPago(con, pago);

                // 3. Actualizamos el prestamo con el nuevo saldo y estado
                try (PreparedStatement ps = con.prepareStatement(sqlPrestamo)) {
                    ps.setDouble(1, nuevoSaldo);
                    ps.setString(2, nuevoEstado);
                    ps.setInt(3, pago.getPrestamoId());
                    ps.executeUpdate();
                }

                con.commit(); // 4. salio bien, guardamos los cambios
                return idPago;
            } catch (SQLException ex) {
                con.rollback(); // 5. algo fallo, deshacemos los cambios
                throw ex;
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error registrando el abono: " + ex.getMessage(), ex);
        }
    }

    /**
     * Inserta un pago usando una conexion que ya esta abierta.
     *
     * Por que recibe la conexion: para que el INSERT quede dentro de la misma
     * transaccion que registrarAbono(). Si abriera su propia conexion, el
     * rollback no lo podria deshacer.
     *
     * @param con  conexion abierta (puede estar dentro de una transaccion)
     * @param pago pago a insertar
     * @return id generado para el pago
     */
    private int insertarPago(Connection con, Pago pago) throws SQLException, CrediYaException {
        String sql = "INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pago.getPrestamoId());
            ps.setDate(2, Date.valueOf(pago.getFechaPago())); // LocalDate -> java.sql.Date
            ps.setDouble(3, pago.getMonto());
            ps.executeUpdate();

            // Recuperamos el id generado con AUTO_INCREMENT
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

    /**
     * Trae todos los pagos ordenados por id.
     *
     * @return lista de pagos
     * @throws CrediYaException si falla la consulta
     */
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

    /**
     * Busca un pago por su id.
     *
     * @param id id del pago
     * @return Optional con el pago, o vacio si no existe
     * @throws CrediYaException si falla la consulta
     */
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

    /**
     * Convierte la fila actual del ResultSet en un objeto Pago.
     * Se reutiliza en listar() y buscarPorId().
     */
    private Pago convertir(ResultSet rs) throws SQLException {
        return new Pago(
                rs.getInt("id"),
                rs.getInt("prestamo_id"),
                rs.getDate("fecha_pago").toLocalDate(), // java.sql.Date -> LocalDate
                rs.getDouble("monto")
        );
    }
}
