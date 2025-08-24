package com.mycompany.proyectofinalyokari.dao;

/**
 *
 * @author Yokari
 */

import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.InvoiceDetail;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para la entidad InvoiceDetail: operaciones CRUD y consultas por factura.
 */
public class InvoiceDetailDao {

    /**
     * Inserta un nuevo detalle de factura.
     */
    public void create(InvoiceDetail detail) throws SQLException {
        String sql = "INSERT INTO invoice_details (invoice_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detail.getInvoiceId());
            ps.setInt(2, detail.getProductId());
            ps.setInt(3, detail.getQuantity());
            ps.setInt(4, detail.getPrice());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    detail.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * Actualiza un detalle de factura existente.
     */
    public void update(InvoiceDetail detail) throws SQLException {
        String sql = "UPDATE invoice_details SET invoice_id = ?, product_id = ?, quantity = ?, price = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getInvoiceId());
            ps.setInt(2, detail.getProductId());
            ps.setInt(3, detail.getQuantity());
            ps.setInt(4, detail.getPrice());
            ps.setInt(5, detail.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un detalle de factura por su ID.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM invoice_details WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un detalle de factura por su ID.
     */
    public Optional<InvoiceDetail> findById(int id) throws SQLException {
        String sql = "SELECT * FROM invoice_details WHERE id = ?";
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
     * Recupera todos los detalles de factura.
     */
    public List<InvoiceDetail> listAll() throws SQLException {
        String sql = "SELECT * FROM invoice_details";
        List<InvoiceDetail> list = new ArrayList<>();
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
     * Lista todos los detalles de una factura específica.
     */
    public List<InvoiceDetail> listByInvoiceId(int invoiceId) throws SQLException {
        String sql = "SELECT * FROM invoice_details WHERE invoice_id = ?";
        List<InvoiceDetail> list = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Mapea una fila de ResultSet a un objeto InvoiceDetail.
     */
    private InvoiceDetail mapRow(ResultSet rs) throws SQLException {
        InvoiceDetail detail = new InvoiceDetail();
        detail.setId(rs.getInt("id"));
        detail.setInvoiceId(rs.getInt("invoice_id"));
        detail.setProductId(rs.getInt("product_id"));
        detail.setQuantity(rs.getInt("quantity"));
        detail.setPrice(rs.getInt("price"));
        return detail;
    }
}
