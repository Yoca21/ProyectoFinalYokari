/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinalyokari.model;

/**
 *
 * @author Yokari
 */

/**
 * Modelo para representar un producto en la aplicación.
 */
public class Product {
    private int id;
    private String name;
    private String description;
    private int price;   // precio en la unidad monetaria menor (p. ej. centavos) o ajusta a double si lo prefieres
    private int stock;   // cantidad en inventario

    /** Constructor vacío requerido por JDBC y frameworks. */
    public Product() { }

    /**
     * Constructor completo.
     *
     * @param id          Identificador único del producto.
     * @param name        Nombre del producto.
     * @param description Descripción opcional.
     * @param price       Precio unitario.
     * @param stock       Stock inicial.
     */
    public Product(int id, String name, String description, int price, int stock) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }

    // Getters

    /** @return el ID del producto */
    public int getId() {
        return id;
    }

    /** @return el nombre del producto */
    public String getName() {
        return name;
    }

    /** @return la descripción del producto */
    public String getDescription() {
        return description;
    }

    /** @return el precio unitario */
    public int getPrice() {
        return price;
    }

    /** @return el stock disponible */
    public int getStock() {
        return stock;
    }

    // Setters

    /** @param id establece el ID del producto */
    public void setId(int id) {
        this.id = id;
    }

    /** @param name establece el nombre del producto */
    public void setName(String name) {
        this.name = name;
    }

    /** @param description establece la descripción del producto */
    public void setDescription(String description) {
        this.description = description;
    }

    /** @param price establece el precio unitario */
    public void setPrice(int price) {
        this.price = price;
    }

    /** @param stock establece el stock disponible */
    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        return "Product{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", description='" + description + '\'' +
               ", price=" + price +
               ", stock=" + stock +
               '}';
    }
}

