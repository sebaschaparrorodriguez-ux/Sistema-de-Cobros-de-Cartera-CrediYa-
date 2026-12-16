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
 * DAO de empleados: aqui estan las consultas SQL de la tabla empleados.
 *
 * POR QUE EXISTE:
 *   Separa el SQL del resto del programa. El servicio de empleados no escribe
 *   ni una linea de SQL, solo le pide a este DAO que guarde, liste o busque.
 *
 * COMO FUNCIONA:
 *   - Pide la conexion a ConexionBD (Singleton).
 *   - Usa PreparedStatement con "?" en vez de pegar los datos en el texto
 *     del SQL. Por que: evita la INYECCION SQL (si alguien escribe comillas
 *     o codigo SQL en el nombre, se guarda como texto y no se ejecuta).
 *   - Usa try-with-resources para que la conexion, el statement y el
 *     ResultSet se cierren solos al terminar, aunque haya un error.
 */
public class EmpleadoDAO implements Repositorio<Empleado> {

    /**
     * Inserta un empleado en la tabla empleados.
     *
     * Como funciona:
     *   1. Prepara el INSERT con un ? por cada columna.
     *   2. Reemplaza cada ? con el dato del empleado.
     *   3. Ejecuta el INSERT.
     *   4. Pide a MySQL el id que genero (AUTO_INCREMENT) y se lo pone al objeto.
     *
     * @param e empleado a guardar
     * @return id asignado por MySQL
     * @throws CrediYaException si falla el INSERT (por ejemplo documento repetido)
     */
    @Override
    public int guardar(Empleado e) throws CrediYaException {
        String sql = "INSERT INTO empleados (nombre, documento, rol, correo, salario) VALUES (?, ?, ?, ?, ?)";

        // RETURN_GENERATED_KEYS: le pedimos a MySQL que nos devuelva el id generado
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDocumento());
            ps.setString(3, e.getRol().name()); // el enum se guarda como texto
            ps.setString(4, e.getCorreo());
            ps.setDouble(5, e.getSalario());
            ps.executeUpdate();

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

    /**
     * Trae todos los empleados ordenados por id.
     *
     * @return lista de empleados
     * @throws CrediYaException si falla la consulta
     */
    @Override
    public List<Empleado> listar() throws CrediYaException {
        String sql = "SELECT * FROM empleados ORDER BY id";
        List<Empleado> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // rs.next() avanza a la siguiente fila; devuelve false cuando ya no hay mas
            while (rs.next()) {
                lista.add(convertir(rs));
            }
        } catch (SQLException ex) {
            throw new CrediYaException("Error listando empleados: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /**
     * Busca un empleado por su id.
     *
     * @param id id del empleado
     * @return Optional con el empleado, o vacio si no existe
     * @throws CrediYaException si falla la consulta
     */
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

    /**
     * Convierte la fila actual del ResultSet en un objeto Empleado.
     *
     * Por que existe: listar() y buscarPorId() hacen la misma conversion,
     * asi que se escribe una sola vez aqui.
     *
     * Como funciona: lee cada columna por su nombre. El rol se pasa a
     * mayusculas antes de convertirlo al enum por si en la BD quedo escrito
     * en minusculas (si no, Rol.valueOf fallaria).
     */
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
