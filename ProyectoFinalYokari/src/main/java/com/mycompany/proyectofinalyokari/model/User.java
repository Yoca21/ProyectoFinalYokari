package com.mycompany.proyectofinalyokari.model;

/**
 *
 * @author Yokari
 */

public class User {
    private int id;
    private String name;
    private String password;
    private String role;       // "admin" o "vendedor"
    private boolean locked;    // cuenta bloqueada tras 5 intentos fallidos
    private int attempts;      // intentos de login fallidos

    public User() { }

    public User(int id, String name, String password, String role, boolean locked, int attempts) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.role = role;
        this.locked = locked;
        this.attempts = attempts;
    }

    // getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public boolean isLocked() { return locked; }
    public int getAttempts() { return attempts; }

    // setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setLocked(boolean locked) { this.locked = locked; }
    public void setAttempts(int attempts) { this.attempts = attempts; }

    @Override
    public String toString() {
        return "User{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", role='" + role + '\'' +
               ", locked=" + locked +
               ", attempts=" + attempts +
               '}';
    }
}
