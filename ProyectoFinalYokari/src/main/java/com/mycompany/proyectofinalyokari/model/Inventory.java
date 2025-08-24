package com.mycompany.proyectofinalyokari.model;



/**
 *
 * @author Yokari
 */

/**
 * Modelo para representar el inventario de un producto.
 * Cada registro asocia un producto con su cantidad disponible.
 */
public class Inventory {
    private int id;           // Identificador único del registro de inventario
    private int productId;    // FK al producto
    private int available;    // Cantidad disponible en inventario

    /** Constructor vacío (requerido por JDBC y frameworks). */
    public Inventory() { }

    /**
     * Constructor completo.
     * @param id         Identificador del inventario
     * @param productId  ID del producto asociado
     * @param available  Cantidad disponible
     */
    public Inventory(int id, int productId, int available) {
        this.id = id;
        this.productId = productId;
        this.available = available;
    }

    // Getters

    /** @return el ID del inventario */
    public int getId() {
        return id;
    }

    /** @return el ID del producto */
    public int getProductId() {
        return productId;
    }

    /** @return la cantidad disponible */
    public int getAvailable() {
        return available;
    }

    // Setters

    /** @param id establece el ID del inventario */
    public void setId(int id) {
        this.id = id;
    }

    /** @param productId establece el ID del producto */
    public void setProductId(int productId) {
        this.productId = productId;
    }

    /** @param available establece la cantidad disponible */
    public void setAvailable(int available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Inventory{" +
               "id=" + id +
               ", productId=" + productId +
               ", available=" + available +
               '}';
    }
}

