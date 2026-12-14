package com.crediya.dao;

import com.crediya.db.ConexionBD;
import com.crediya.exception.CrediYaException;
import com.crediya.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de clientes: consultas SQL de la tabla clientes.
 */
public class ClienteDAO implements Repositorio<Cliente> {

    @Override
    public int guardar(Cliente c) throws CrediYaException {
        String sql = "INSERT INTO clientes (nombre, documento, correo, telefono) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDocumento());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getTelefono());
            ps.executeUpdate();

            // Recuperamos el id generado por MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    c.setId(id);
                    return id;
                }
            }
            throw new CrediYaException("No se obtuvo el id del cliente guardado");
        } catch (SQLException ex) {
            throw new CrediYaException("Error guardando el cliente: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Cliente> listar() throws CrediYaException {
        String sql = "SELECT * FROM clientes ORDER BY id";
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error listando clientes: " + ex.getMessage(), ex);
        }
        return lista;
    }

    @Override
    public Optional<Cliente> buscarPorId(int id) throws CrediYaException {
        String sql = "SELECT * FROM clientes WHERE id = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(convertir(rs));
                }
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error buscando el cliente: " + ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    // Convierte una fila de la tabla en un objeto Cliente
    private Cliente convertir(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("documento"),
                rs.getString("correo"),
                rs.getString("telefono")
        );
    }
}
