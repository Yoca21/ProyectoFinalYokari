package com.mycompany.proyectofinalyokari.model;

/**
 *
 * @author Yokari
 */


/**
 * Modelo para representar el detalle de una factura.
 */
public class InvoiceDetail {
    private int id;
    private int invoiceId;
    private int productId;
    private int quantity;
    private int price;     // precio unitario al momento de la venta

    /** Constructor vacío (requerido por JDBC y frameworks). */
    public InvoiceDetail() { }

    /**
     * Constructor completo.
     *
     * @param id         Identificador único del detalle.
     * @param invoiceId  ID de la factura asociada.
     * @param productId  ID del producto vendido.
     * @param quantity   Cantidad vendida.
     * @param price      Precio unitario aplicado.
     */
    public InvoiceDetail(int id, int invoiceId, int productId, int quantity, int price) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters

    /** @return el ID del detalle */
    public int getId() {
        return id;
    }

    /** @return el ID de la factura */
    public int getInvoiceId() {
        return invoiceId;
    }

    /** @return el ID del producto */
    public int getProductId() {
        return productId;
    }

    /** @return la cantidad vendida */
    public int getQuantity() {
        return quantity;
    }

    /** @return el precio unitario aplicado */
    public int getPrice() {
        return price;
    }

    // Setters

    /** @param id establece el ID del detalle */
    public void setId(int id) {
        this.id = id;
    }

    /** @param invoiceId establece el ID de la factura */
    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    /** @param productId establece el ID del producto */
    public void setProductId(int productId) {
        this.productId = productId;
    }

    /** @param quantity establece la cantidad vendida */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** @param price establece el precio unitario aplicado */
    public void setPrice(int price) {
        this.price = price;
    }

    /**
     * Calcula el subtotal de este detalle: quantity * price.
     *
     * @return subtotal de la línea de factura.
     */
    public int getSubtotal() {
        return this.quantity * this.price;
    }

    @Override
    public String toString() {
        return "InvoiceDetail{" +
               "id=" + id +
               ", invoiceId=" + invoiceId +
               ", productId=" + productId +
               ", quantity=" + quantity +
               ", price=" + price +
               '}';
    }
}

