package com.mycompany.proyectofinalyokari.ui;

import com.mycompany.proyectofinalyokari.dao.ClientDao;
import com.mycompany.proyectofinalyokari.dao.InvoiceDao;
import com.mycompany.proyectofinalyokari.dao.InvoiceDetailDao;
import com.mycompany.proyectofinalyokari.dao.ProductDao;
import com.mycompany.proyectofinalyokari.model.Client;
import com.mycompany.proyectofinalyokari.model.Invoice;
import com.mycompany.proyectofinalyokari.model.InvoiceDetail;
import com.mycompany.proyectofinalyokari.model.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Yokari
 */

/**
 * Panel para gestión de facturas: listar, ver detalles y crear nuevas facturas.
 */
public class InvoicePanel extends JPanel {
    private InvoiceDao invoiceDao = new InvoiceDao();
    private InvoiceDetailDao detailDao = new InvoiceDetailDao();
    private ClientDao clientDao = new ClientDao();
    private ProductDao productDao = new ProductDao();

    private DefaultTableModel invoiceModel = new DefaultTableModel(
        new String[]{"ID", "Fecha", "Cliente", "Total"}, 0
    );
    private JTable invoiceTable = new JTable(invoiceModel);

    private DefaultTableModel detailModel = new DefaultTableModel(
        new String[]{"ID", "Producto", "Cantidad", "Precio", "Subtotal"}, 0
    );
    private JTable detailTable = new JTable(detailModel);

    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public InvoicePanel() {
        setLayout(new BorderLayout());

        // Panel de facturas (arriba) y detalles (abajo)
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setTopComponent(new JScrollPane(invoiceTable));
        // Ocultar columna ID de detalle en la vista
        detailTable.removeColumn(detailTable.getColumnModel().getColumn(0));
        split.setBottomComponent(new JScrollPane(detailTable));
        split.setDividerLocation(200);
        add(split, BorderLayout.CENTER);

        // Botones
        JPanel btnPanel = new JPanel();
        JButton btnNew = new JButton("Nueva Factura");
        JButton btnDelete = new JButton("Eliminar");
        JButton btnRefresh = new JButton("Refrescar");

        btnNew.addActionListener(e -> showCreateDialog());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> refreshAll());

        btnPanel.add(btnNew);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);
        add(btnPanel, BorderLayout.SOUTH);

        // Cargar datos iniciales
        loadInvoices();

        // Listener para mostrar detalles al seleccionar factura
        invoiceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails();
        });
    }

    private void loadInvoices() {
        try {
            invoiceModel.setRowCount(0);
            List<Invoice> list = invoiceDao.listAll();
            for (Invoice inv : list) {
                // Calcular total sumando detalles
                List<InvoiceDetail> dets = detailDao.listByInvoiceId(inv.getId());
                int total = dets.stream().mapToInt(d -> d.getQuantity() * d.getPrice()).sum();
                // Obtener nombre de cliente
                Optional<Client> optC = clientDao.findById(inv.getClientId());
                String clientName = optC.map(Client::getName).orElse("<desconocido>");
                invoiceModel.addRow(new Object[]{
                    inv.getId(),
                    inv.getDate().format(DATE_FMT),
                    clientName,
                    total
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error al cargar facturas", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetails() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) {
            detailModel.setRowCount(0);
            return;
        }
        int id = (int) invoiceModel.getValueAt(row, 0);
        try {
            List<InvoiceDetail> dets = detailDao.listByInvoiceId(id);
            detailModel.setRowCount(0);
            for (InvoiceDetail d : dets) {
                // Obtener nombre de producto
                Optional<Product> optP = productDao.findById(d.getProductId());
                String prodName = optP.map(Product::getName).orElse("<desconocido>");
                detailModel.addRow(new Object[]{
                    d.getId(), prodName,
                    d.getQuantity(), d.getPrice(),
                    d.getQuantity() * d.getPrice()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error al cargar detalles", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCreateDialog() {
        try {
            // Clientes
            List<Client> clients = clientDao.listAll();
            JComboBox<Client> cbClient = new JComboBox<>(clients.toArray(new Client[0]));
            // Modelo para detalles temporales
            DefaultTableModel tempModel = new DefaultTableModel(
                new String[]{"ID", "Producto", "Cantidad", "Precio", "Subtotal"}, 0
            );
            JTable tempTable = new JTable(tempModel);
            tempTable.removeColumn(tempTable.getColumnModel().getColumn(0));

            JLabel lblTotal = new JLabel("Total: 0");

            // Botones para líneas
            JButton btnAddLine = new JButton("Agregar Producto");
            JButton btnRemoveLine = new JButton("Eliminar Producto");

            btnAddLine.addActionListener(evt -> {
                try {
                    // Selección de producto y cantidad
                    List<Product> products = productDao.listAll();
                    JComboBox<Product> cbProd = new JComboBox<>(products.toArray(new Product[0]));
                    JTextField tfQty = new JTextField(5);
                    int op = JOptionPane.showConfirmDialog(this, new Object[]{
                            "Producto:", cbProd, "Cantidad:", tfQty
                        }, "Agregar línea", JOptionPane.OK_CANCEL_OPTION);
                    if (op != JOptionPane.OK_OPTION) return;
                    Product p = (Product) cbProd.getSelectedItem();
                    int qty = Integer.parseInt(tfQty.getText());
                    int price = p.getPrice();
                    tempModel.addRow(new Object[]{
                        p.getId(), p.getName(), qty, price, qty * price
                    });
                    // Actualizar total
                    int total = 0;
                    for (int i = 0; i < tempModel.getRowCount(); i++) {
                        total += (int) tempModel.getValueAt(i, 4);
                    }
                    lblTotal.setText("Total: " + total);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error",
                        JOptionPane.WARNING_MESSAGE);
                } catch (SQLException ex) {
                    Logger.getLogger(InvoicePanel.class.getName()).log(Level.SEVERE, null, ex);
                }
            });

            btnRemoveLine.addActionListener(evt -> {
                int r = tempTable.getSelectedRow();
                if (r >= 0) tempModel.removeRow(r);
                // Recalcular total
                int total = 0;
                for (int i = 0; i < tempModel.getRowCount(); i++) {
                    total += (int) tempModel.getValueAt(i, 4);
                }
                lblTotal.setText("Total: " + total);
            });

            // Construir panel de diálogo
            JPanel panel = new JPanel(new BorderLayout(5,5));
            JPanel north = new JPanel();
            north.add(new JLabel("Cliente:")); north.add(cbClient);
            panel.add(north, BorderLayout.NORTH);
            panel.add(new JScrollPane(tempTable), BorderLayout.CENTER);
            JPanel south = new JPanel();
            south.add(btnAddLine); south.add(btnRemoveLine); south.add(lblTotal);
            panel.add(south, BorderLayout.SOUTH);

            int option = JOptionPane.showConfirmDialog(
                this, panel, "Crear Factura",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (option != JOptionPane.OK_OPTION) return;

            // Guardar factura
            Invoice inv = new Invoice();
            inv.setDate(LocalDateTime.now());
            Client selC = (Client) cbClient.getSelectedItem();
            inv.setClientId(selC.getId());
            invoiceDao.create(inv);
            // Guardar detalles
            for (int i = 0; i < tempModel.getRowCount(); i++) {
                InvoiceDetail d = new InvoiceDetail();
                d.setInvoiceId(inv.getId());
                d.setProductId((int) tempModel.getValueAt(i, 0));
                d.setQuantity((int) tempModel.getValueAt(i, 2));
                d.setPrice((int) tempModel.getValueAt(i, 3));
                detailDao.create(d);
            }
            // Refrescar
            loadInvoices();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) return;
        int id = (int) invoiceModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar factura seleccionada?", "Confirmar",
            JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            // Eliminar detalles primero
            List<InvoiceDetail> dets = detailDao.listByInvoiceId(id);
            for (InvoiceDetail d : dets) {
                detailDao.delete(d.getId());
            }
            invoiceDao.delete(id);
            loadInvoices();
            detailModel.setRowCount(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error al eliminar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAll() {
        loadInvoices();
        detailModel.setRowCount(0);
    }
}
