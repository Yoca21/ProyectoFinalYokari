package com.mycompany.proyectofinalyokari.dao;

import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.InventoryMovement;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 *
 * @author Yokari
 */

/**
 * DAO para InventoryMovement: operaciones CRUD y consultas por producto o rango de fechas.
 */
public class InventoryMovementDao {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Inserta un nuevo movimiento en la tabla inventory_movements.
     */
    public void create(InventoryMovement m) throws SQLException {
        String sql = "INSERT INTO inventory_movements (product_id, date, quantity, type, reason) VALUES (?,?,?,?,?)";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getProductId());
            ps.setString(2, m.getDate().format(FORMATTER));
            ps.setInt(3, m.getQuantity());
            ps.setString(4, m.getType());
            ps.setString(5, m.getReason());
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza los datos de un movimiento existente.
     */
    public void update(InventoryMovement m) throws SQLException {
        String sql = "UPDATE inventory_movements SET product_id=?, date=?, quantity=?, type=?, reason=? WHERE id=?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getProductId());
            ps.setString(2, m.getDate().format(FORMATTER));
            ps.setInt(3, m.getQuantity());
            ps.setString(4, m.getType());
            ps.setString(5, m.getReason());
            ps.setInt(6, m.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un movimiento por su ID.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM inventory_movements WHERE id=?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un movimiento por su ID.
     */
    public Optional<InventoryMovement> findById(int id) throws SQLException {
        String sql = "SELECT * FROM inventory_movements WHERE id=?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(mapRow(rs));
            }
        }
    }

    /**
     * Lista todos los movimientos en orden cronológico.
     */
    public List<InventoryMovement> listAll() throws SQLException {
        String sql = "SELECT * FROM inventory_movements ORDER BY date";
        List<InventoryMovement> list = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Lista movimientos de un producto específico.
     */
    public List<InventoryMovement> listByProductId(int productId) throws SQLException {
        String sql = "SELECT * FROM inventory_movements WHERE product_id=? ORDER BY date";
        List<InventoryMovement> list = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lista movimientos en un rango de fechas (inclusive).
     */
    public List<InventoryMovement> listByDateRange(LocalDateTime from, LocalDateTime to) throws SQLException {
        String sql = "SELECT * FROM inventory_movements WHERE date>=? AND date<=? ORDER BY date";
        List<InventoryMovement> list = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, from.format(FORMATTER));
            ps.setString(2, to.format(FORMATTER));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Mapea una fila de ResultSet a un InventoryMovement.
     */
    private InventoryMovement mapRow(ResultSet rs) throws SQLException {
        InventoryMovement m = new InventoryMovement();
        m.setId(rs.getInt("id"));
        m.setProductId(rs.getInt("product_id"));
        m.setDate(LocalDateTime.parse(rs.getString("date"), FORMATTER));
        m.setQuantity(rs.getInt("quantity"));
        m.setType(rs.getString("type"));
        m.setReason(rs.getString("reason"));
        return m;
    }
}

