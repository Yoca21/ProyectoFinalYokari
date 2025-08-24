package com.mycompany.proyectofinalyokari.model;

/**
 *
 * @author Yokari
 */


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo para representar una factura en la aplicación.
 */
public class Invoice {
    private int id;
    private LocalDateTime date;
    private int clientId;
    private List<InvoiceDetail> details = new ArrayList<>();

    /** Constructor vacío. */
    public Invoice() { }

    /**
     * Constructor completo (sin detalles).
     *
     * @param id       Identificador de la factura.
     * @param date     Fecha y hora de emisión.
     * @param clientId ID del cliente asociado.
     */
    public Invoice(int id, LocalDateTime date, int clientId) {
        this.id = id;
        this.date = date;
        this.clientId = clientId;
    }

    // Getters

    /** @return el ID de la factura */
    public int getId() {
        return id;
    }

    /** @return la fecha y hora de emisión */
    public LocalDateTime getDate() {
        return date;
    }

    /** @return el ID del cliente */
    public int getClientId() {
        return clientId;
    }

    /** @return la lista de detalles de la factura */
    public List<InvoiceDetail> getDetails() {
        return details;
    }

    // Setters

    /** @param id establece el ID de la factura */
    public void setId(int id) {
        this.id = id;
    }

    /** @param date establece la fecha y hora de emisión */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /** @param clientId establece el ID del cliente */
    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    /** @param details establece la lista de detalles */
    public void setDetails(List<InvoiceDetail> details) {
        this.details = details;
    }

    /**
     * Añade un detalle a la factura.
     * @param detail Detalle a agregar.
     */
    public void addDetail(InvoiceDetail detail) {
        this.details.add(detail);
    }

    /**
     * Calcula el total de la factura sumando cada detalle (quantity * price).
     * @return el total acumulado.
     */
    public int calculateTotal() {
        return details.stream()
                      .mapToInt(d -> d.getQuantity() * d.getPrice())
                      .sum();
    }

    @Override
    public String toString() {
        return "Invoice{" +
               "id=" + id +
               ", date=" + date +
               ", clientId=" + clientId +
               ", details=" + details +
               '}';
    }
}

