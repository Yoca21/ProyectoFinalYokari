/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalyokari.dao;

import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.Inventory;

/**
 *
 * @author Yokari
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para la entidad Inventory: operaciones CRUD sobre la tabla inventory.
 */
public class InventoryDao {

    /**
     * Inserta un nuevo registro de inventario.
     * @param inv Inventory con productId y available (id se ignora).
     */
    public void create(Inventory inv) throws SQLException {
        String sql = "INSERT INTO inventory (product_id, available) VALUES (?, ?)";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inv.getProductId());
            ps.setInt(2, inv.getAvailable());
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza el registro completo de inventario.
     * @param inv Inventory con id válido y nuevos valores.
     */
    public void update(Inventory inv) throws SQLException {
        String sql = "UPDATE inventory SET product_id = ?, available = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inv.getProductId());
            ps.setInt(2, inv.getAvailable());
            ps.setInt(3, inv.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza solamente la cantidad disponible de un producto.
     * @param productId  ID del producto.
     * @param newAmount  Nueva cantidad disponible.
     */
    public void updateAvailable(int productId, int newAmount) throws SQLException {
        String sql = "UPDATE inventory SET available = ? WHERE product_id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newAmount);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un registro de inventario por su ID.
     * @param id Identificador del inventario a eliminar.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un inventario por su ID.
     * @param id Identificador del inventario.
     * @return Optional con el Inventory si existe, o vacío.
     */
    public Optional<Inventory> findById(int id) throws SQLException {
        String sql = "SELECT * FROM inventory WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Inventory(
                    rs.getInt("id"),
                    rs.getInt("product_id"),
                    rs.getInt("available")
                ));
            }
        }
    }

    /**
     * Busca el inventario asociado a un producto.
     * @param productId ID del producto.
     * @return Optional con el Inventory si existe, o vacío.
     */
    public Optional<Inventory> findByProductId(int productId) throws SQLException {
        String sql = "SELECT * FROM inventory WHERE product_id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Inventory(
                    rs.getInt("id"),
                    rs.getInt("product_id"),
                    rs.getInt("available")
                ));
            }
        }
    }

    /**
     * Recupera todos los registros de inventario.
     * @return Lista de Inventory.
     */
    public List<Inventory> listAll() throws SQLException {
        String sql = "SELECT * FROM inventory";
        List<Inventory> list = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Inventory(
                    rs.getInt("id"),
                    rs.getInt("product_id"),
                    rs.getInt("available")
                ));
            }
        }
        return list;
    }
}

