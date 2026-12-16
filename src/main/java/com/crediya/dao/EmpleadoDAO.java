package com.crediya.dao;

import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de empleados: aqui estan todas las consultas SQL de la tabla empleados.
 * Usamos PreparedStatement con "?" para evitar inyeccion SQL.
 */
public class EmpleadoDAO implements Repositorio<Empleado> {

    @Override
    public int guardar(Empleado e) throws CrediYaException {
        String sql = "INSERT INTO empleados (nombre, documento, rol, correo, salario) VALUES (?, ?, ?, ?, ?)";

        // try-with-resources: la conexion y el statement se cierran solos al terminar
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Reemplazamos cada ? con su valor
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDocumento());
            ps.setString(3, e.getRol().name());
            ps.setString(4, e.getCorreo());
            ps.setDouble(5, e.getSalario());
            ps.executeUpdate();

            // Pedimos el id que MySQL genero con AUTO_INCREMENT
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    e.setId(id);
                    return id;
                }
            }
            throw new CrediYaException("No se obtuvo el id del empleado guardado");
        } catch (SQLException ex) {
            throw new CrediYaException("Error guardando el empleado: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Empleado> listar() throws CrediYaException {
        String sql = "SELECT * FROM empleados ORDER BY id";
        List<Empleado> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorremos fila por fila y convertimos cada una en un objeto Empleado
            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error listando empleados: " + ex.getMessage(), ex);
        }
        return lista;
    }

    @Override
    public Optional<Empleado> buscarPorId(int id) throws CrediYaException {
        String sql = "SELECT * FROM empleados WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(convertir(rs));
                }
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error buscando el empleado: " + ex.getMessage(), ex);
        }
        return Optional.empty(); // no se encontro
    }

    // Convierte una fila del ResultSet en un objeto Empleado
    private Empleado convertir(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("documento"),
                Rol.valueOf(rs.getString("rol").trim().toUpperCase()),
                rs.getString("correo"),
                rs.getDouble("salario")
        );
    }
}
