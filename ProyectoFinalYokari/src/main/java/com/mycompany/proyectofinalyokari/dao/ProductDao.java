/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalyokari.dao;



import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;




/**
 *
 * @author Yokari
 */

/**
 * DAO para la entidad Product: ofrece operaciones CRUD
 * y funciones específicas de negocio (precio, stock, alarma).
 */

public class ProductDao {

    /**
     * Inserta un nuevo producto en la base de datos.
     * @param p Product con name, description, price y stock.
     */
    public void create(Product p) throws SQLException {
        String sql = "INSERT INTO products (name, description, price, stock) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setInt(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza todos los campos de un producto existente.
     * @param p Product con id y nuevos valores.
     */
    public void update(Product p) throws SQLException {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setInt(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un producto por su ID.
     * @param id Identificador del producto.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un producto por su ID.
     * @param id Identificador del producto.
     * @return Optional con el Product si existe, o vacío.
     */
    public Optional<Product> findById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Product p = new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("price"),
                    rs.getInt("stock")
                );
                return Optional.of(p);
            }
        }
    }

    /**
     * Recupera todos los productos de la base de datos.
     * @return Lista de todos los Product registrados.
     */
    public List<Product> listAll() throws SQLException {
        String sql = "SELECT * FROM products";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("price"),
                    rs.getInt("stock")
                ));
            }
        }
        return products;
    }

    /**
     * Actualiza únicamente el precio de un producto.
     * @param productId ID del producto.
     * @param newPrice  Nuevo precio unitario.
     */
    public void updatePrice(int productId, int newPrice) throws SQLException {
        String sql = "UPDATE products SET price = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newPrice);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza únicamente el stock de un producto.
     * @param productId ID del producto.
     * @param newStock  Nueva cantidad en inventario.
     */
    public void updateStock(int productId, int newStock) throws SQLException {
        String sql = "UPDATE products SET stock = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    /**
     * Encuentra todos los productos con stock por debajo de un umbral.
     * @param threshold Cantidad mínima tolerable.
     * @return Lista de productos con stock < threshold.
     */
    public List<Product> findLowStock(int threshold) throws SQLException {
        String sql = "SELECT * FROM products WHERE stock < ?";
        List<Product> low = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    low.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("price"),
                        rs.getInt("stock")
                    ));
                }
            }
        }
        return low;
    }
}

