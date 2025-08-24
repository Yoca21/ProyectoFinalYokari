package com.mycompany.proyectofinalyokari.dao;

import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.Invoice;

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
 * DAO para la entidad Invoice: operaciones CRUD y consultas por cliente o rango de fechas.
 */
public class InvoiceDao {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Inserta una nueva factura.
     * Almacena la fecha y el cliente, y asigna el ID generado al objeto Invoice.
     */
    public void create(Invoice invoice) throws SQLException {
        String sql = "INSERT INTO invoices (date, client_id) VALUES (?, ?)";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoice.getDate().format(FORMATTER));
            ps.setInt(2, invoice.getClientId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    invoice.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * Actualiza la fecha o el cliente de una factura.
     */
    public void update(Invoice invoice) throws SQLException {
        String sql = "UPDATE invoices SET date = ?, client_id = ? WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoice.getDate().format(FORMATTER));
            ps.setInt(2, invoice.getClientId());
            ps.setInt(3, invoice.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina una factura por su ID.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM invoices WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca una factura por su ID.
     */
    public Optional<Invoice> findById(int id) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE id = ?";
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRow(rs));
            }
        }
    }

    /**
     * Recupera todas las facturas.
     */
    public List<Invoice> listAll() throws SQLException {
        String sql = "SELECT * FROM invoices ORDER BY date";
        List<Invoice> list = new ArrayList<>();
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
     * Lista facturas de un cliente específico.
     */
    public List<Invoice> listByClientId(int clientId) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE client_id = ? ORDER BY date";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lista facturas en un rango de fechas (inclusive).
     */
    public List<Invoice> listByDateRange(LocalDateTime from, LocalDateTime to) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE date >= ? AND date <= ? ORDER BY date";
        List<Invoice> list = new ArrayList<>();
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
     * Mapea una fila de ResultSet a un objeto Invoice.
     */
    private Invoice mapRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setId(rs.getInt("id"));
        inv.setDate(LocalDateTime.parse(rs.getString("date"), FORMATTER));
        inv.setClientId(rs.getInt("client_id"));
        return inv;
    }
}

