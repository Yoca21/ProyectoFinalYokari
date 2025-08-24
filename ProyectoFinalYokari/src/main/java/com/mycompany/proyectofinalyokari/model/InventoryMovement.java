package com.mycompany.proyectofinalyokari.model;

/**
 *
 * @author Yokari
 */

import java.time.LocalDateTime;

/**
 * Representa un movimiento de inventario: entrada (IN) o salida (OUT).
 */
public class InventoryMovement {
    private int id;
    private int productId;
    private LocalDateTime date;  // fecha y hora del movimiento
    private int quantity;        // cantidad movida
    private String type;         // "IN" o "OUT"
    private String reason;       // motivo o descripción

    /** Constructor vacío. */
    public InventoryMovement() { }

    /**
     * Constructor completo.
     *
     * @param id         Identificador del movimiento.
     * @param productId  ID del producto asociado.
     * @param date       Fecha y hora del movimiento.
     * @param quantity   Cantidad movida.
     * @param type       Tipo: "IN" o "OUT".
     * @param reason     Motivo o descripción del movimiento.
     */
    public InventoryMovement(int id, int productId, LocalDateTime date,
                             int quantity, String type, String reason) {
        this.id = id;
        this.productId = productId;
        this.date = date;
        this.quantity = quantity;
        this.type = type;
        this.reason = reason;
    }

    // Getters

    public int getId() {
        return id;
    }

    public int getProductId() {
        return productId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getType() {
        return type;
    }

    public String getReason() {
        return reason;
    }

    // Setters

    public void setId(int id) {
        this.id = id;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "InventoryMovement{" +
               "id=" + id +
               ", productId=" + productId +
               ", date=" + date +
               ", quantity=" + quantity +
               ", type='" + type + '\'' +
               ", reason='" + reason + '\'' +
               '}';
    }
}

