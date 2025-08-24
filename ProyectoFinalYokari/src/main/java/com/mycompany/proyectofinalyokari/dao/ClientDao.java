
package com.mycompany.proyectofinalyokari.dao;

/**
 *
 * @author Yokari
 */

import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para la entidad Client: ofrece operaciones CRUD sobre la tabla clients.
 */
public class ClientDao {

    /**
     * Inserta un nuevo cliente en la base de datos.
     * @param c Objeto Client con name, email y tel (id se ignora).
     */
    public void create(Client c) throws SQLException {
        String sql = "INSERT INTO clients (name, email, tel) VALUES (?, ?, ?)";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getTel());
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza los datos de un cliente existente.
     * @param c Client con id válido y nuevos valores en name, email y tel.
     */
    public void update(Client c) throws SQLException {
        String sql = "UPDATE clients SET name = ?, email = ?, tel = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getTel());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un cliente por su ID.
     * @param id Identificador del cliente a eliminar.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un cliente por su ID.
     * @param id Identificador del cliente.
     * @return Optional con el Client si existe, o vacío si no.
     */
    public Optional<Client> findById(int id) throws SQLException {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Client c = new Client(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("tel")
                );
                return Optional.of(c);
            }
        }
    }

    /**
     * Recupera todos los clientes de la base de datos.
     * @return Lista de todos los Client registrados.
     */
    public List<Client> listAll() throws SQLException {
        String sql = "SELECT * FROM clients";
        List<Client> clients = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(new Client(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("tel")
                ));
            }
        }
        return clients;
    }
}

