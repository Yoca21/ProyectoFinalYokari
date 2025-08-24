package com.mycompany.proyectofinalyokari.service;

import com.mycompany.proyectofinalyokari.dao.UserDao;
import com.mycompany.proyectofinalyokari.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class AuthService {
    private UserDao userDao = new UserDao();

    /**
     * Login: delega en UserDao.authenticate (gestiona intentos y bloqueo).
     */
    public User login(String username, String password) throws Exception {
        return userDao.authenticate(username, password);
    }

    /**
     * Cambia la contraseña validando la actual.
     */
    public void changePassword(User u, String oldPwd, String newPwd) throws Exception {
        if (!u.getPassword().equals(oldPwd)) {
            throw new IllegalArgumentException("Contraseña actual incorrecta");
        }
        u.setPassword(newPwd);
        userDao.update(u);
    }

    /**
     * Crea un nuevo usuario con rol (admin/vendedor).
     * El password se almacena tal cual, pero en
     * producción deberías hashearlo (BCrypt, etc.).
     */
    public void register(String username, String password, String role) throws SQLException {
        // opcional: validar rol (“admin” o “vendedor”) antes de persistir
        User u = new User();
        u.setName(username);
        u.setPassword(password);
        u.setRole(role);
        u.setLocked(false);
        u.setAttempts(0);
        userDao.create(u);
    }

    /**
     * Reasigna rol a un usuario existente.
     */
    public void assignRole(int userId, String newRole) throws SQLException {
        Optional<User> opt = userDao.findById(userId);
        if (!opt.isPresent()) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        User u = opt.get();
        u.setRole(newRole);
        userDao.update(u);
    }

    /**
     * Desbloquea una cuenta (resetear locked + attempts).
     */
    public void unlockUser(int userId) throws SQLException {
        Optional<User> opt = userDao.findById(userId);
        if (!opt.isPresent()) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        User u = opt.get();
        u.setLocked(false);
        u.setAttempts(0);
        userDao.update(u);
    }

    /**
     * Devuelve la lista de todos los usuarios (para la vista admin).
     */
    public List<User> listUsers() throws SQLException {
        return userDao.listAll();
    }
}
