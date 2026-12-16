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
 *
 * POR QUE EXISTE:
 *   Separa el SQL de la logica. ClienteService solo le pide datos a este DAO.
 *
 * COMO FUNCIONA:
 *   Igual que los demas DAO: conexion por ConexionBD (Singleton),
 *   PreparedStatement con "?" para evitar inyeccion SQL y try-with-resources
 *   para cerrar los recursos automaticamente.
 */
public class ClienteDAO implements Repositorio<Cliente> {

    /**
     * Inserta un cliente en la tabla clientes y le asigna el id generado.
     *
     * @param c cliente a guardar
     * @return id asignado por MySQL
     * @throws CrediYaException si falla el INSERT
     */
    @Override
    public int guardar(Cliente c) throws CrediYaException {
        String sql = "INSERT INTO clientes (nombre, documento, correo, telefono) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Reemplazamos cada ? con el dato del cliente (en el mismo orden del INSERT)
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDocumento());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getTelefono());
            ps.executeUpdate();

            // Recuperamos el id que MySQL genero con AUTO_INCREMENT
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

    /**
     * Trae todos los clientes ordenados por id.
     *
     * @return lista de clientes
     * @throws CrediYaException si falla la consulta
     */
    @Override
    public List<Cliente> listar() throws CrediYaException {
        String sql = "SELECT * FROM clientes ORDER BY id";
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Cada fila del resultado se convierte en un objeto Cliente
            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error listando clientes: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /**
     * Busca un cliente por su id.
     *
     * @param id id del cliente
     * @return Optional con el cliente, o vacio si no existe
     * @throws CrediYaException si falla la consulta
     */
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

    /**
     * Convierte la fila actual del ResultSet en un objeto Cliente.
     * Se reutiliza en listar() y buscarPorId() para no repetir codigo.
     */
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
