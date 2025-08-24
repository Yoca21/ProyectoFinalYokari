package com.mycompany.proyectofinalyokari.dao;

import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Yokari
 */
public class UserDao {

    private static final int MAX_ATTEMPTS = 5;

    /**
     * Inserta un nuevo usuario en la BD.
     */
    public void create(User u) throws SQLException {
        String sql = "INSERT INTO users (name,password,role) VALUES (?,?,?)";
        try (Connection c = DataSource.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, u.getName());
            p.setString(2, u.getPassword());
            p.setString(3, u.getRole());
            p.executeUpdate();
        }
    }

    /**
     * Busca un usuario por su nombre de usuario.
     */
    public Optional<User> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM users WHERE name = ?";
        try (Connection c = DataSource.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, name);
            ResultSet rs = p.executeQuery();
            if (!rs.next()) {
                return Optional.empty();
            }
            User u = new User(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getInt("locked") == 1,
                    rs.getInt("attempts")
            );
            return Optional.of(u);
        }
    }

    /**
     * Busca un usuario por su ID.
     */
    public Optional<User> findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                User u = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getInt("locked") == 1,
                        rs.getInt("attempts")
                );
                return Optional.of(u);
            }
        }
    }

    /**
     * Devuelve todos los usuarios de la tabla.
     */
    public List<User> listAll() throws SQLException {
        String sql = "SELECT * FROM users";
        List<User> users = new ArrayList<>();
        try (Connection conn = DataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getInt("locked") == 1,
                        rs.getInt("attempts")
                );
                users.add(u);
            }
        }
        return users;
    }

    /**
     * Actualiza todos los campos modificables de un usuario.
     */
    public void update(User u) throws SQLException {
        String sql = "UPDATE users SET password=?, role=?, locked=?, attempts=? WHERE id=?";
        try (Connection c = DataSource.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, u.getPassword());
            p.setString(2, u.getRole());
            p.setInt(3, u.isLocked() ? 1 : 0);
            p.setInt(4, u.getAttempts());
            p.setInt(5, u.getId());
            p.executeUpdate();
        }
    }

    /**
     * Elimina un usuario (si lo necesitas).
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection c = DataSource.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    /**
     * Autentica al usuario: - Si la cuenta está bloqueada, lanza
     * IllegalAccessException. - Si la contraseña coincide, resetea intentos y
     * devuelve el User. - Si falla, incrementa intentos y bloquea tras
     * MAX_ATTEMPTS.
     */
    public User authenticate(String name, String pwd) throws SQLException, IllegalAccessException {
        Optional<User> opt = findByName(name);
        if (!opt.isPresent()) {
            throw new IllegalAccessException("Usuario no existe");
        }
        User u = opt.get();
        if (u.isLocked()) {
            throw new IllegalAccessException("Cuenta bloqueada tras demasiados intentos fallidos");
        }

        if (u.getPassword().equals(pwd)) {
            // Login exitoso → resetear intentos
            u.setAttempts(0);
            update(u);
            return u;
        } else {
            // Login fallido → incrementar contador
            u.setAttempts(u.getAttempts() + 1);
            if (u.getAttempts() >= MAX_ATTEMPTS) {
                u.setLocked(true);
            }
            update(u);
            throw new IllegalAccessException("Credenciales inválidas");
        }
    }
}
