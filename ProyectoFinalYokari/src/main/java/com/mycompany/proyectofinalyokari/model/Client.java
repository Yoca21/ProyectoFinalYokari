package com.mycompany.proyectofinalyokari.model;

/**
 *
 * @author Yokari
 */


/**
 * Modelo para representar un cliente en la aplicación.
 */
public class Client {
    private int id;
    private String name;
    private String email;
    private String tel;

    /** Constructor vacío (requerido por algunos frameworks y para JDBC). */
    public Client() { }

    /**
     * Constructor completo.
     * @param id     Identificador único del cliente.
     * @param name   Nombre completo del cliente.
     * @param email  Correo electrónico de contacto.
     * @param tel    Teléfono de contacto.
     */
    public Client(int id, String name, String email, String tel) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.tel = tel;
    }

    // Getters

    /** @return el ID del cliente */
    public int getId() {
        return id;
    }

    /** @return el nombre del cliente */
    public String getName() {
        return name;
    }

    /** @return el email del cliente */
    public String getEmail() {
        return email;
    }

    /** @return el teléfono del cliente */
    public String getTel() {
        return tel;
    }

    // Setters

    /** @param id establece el ID del cliente */
    public void setId(int id) {
        this.id = id;
    }

    /** @param name establece el nombre del cliente */
    public void setName(String name) {
        this.name = name;
    }

    /** @param email establece el correo electrónico del cliente */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @param tel establece el teléfono del cliente */
    public void setTel(String tel) {
        this.tel = tel;
    }

    @Override
    public String toString() {
        return "Client{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", email='" + email + '\'' +
               ", tel='" + tel + '\'' +
               '}';
    }
}

