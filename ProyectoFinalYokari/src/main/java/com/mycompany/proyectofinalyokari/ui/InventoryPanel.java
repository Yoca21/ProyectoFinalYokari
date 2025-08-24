package com.mycompany.proyectofinalyokari.ui;

import com.mycompany.proyectofinalyokari.dao.InventoryDao;
import com.mycompany.proyectofinalyokari.dao.InventoryMovementDao;
import com.mycompany.proyectofinalyokari.dao.ProductDao;
import com.mycompany.proyectofinalyokari.model.Inventory;
import com.mycompany.proyectofinalyokari.model.InventoryMovement;
import com.mycompany.proyectofinalyokari.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Yokari
 */

/**
 * Panel para gestionar el inventario y los movimientos (entrada/salida).
 */
public class InventoryPanel extends JPanel {
    private InventoryDao inventoryDao = new InventoryDao();
    private InventoryMovementDao movementDao = new InventoryMovementDao();
    private ProductDao productDao = new ProductDao();

    private DefaultTableModel invModel = new DefaultTableModel(
        new String[]{"ID", "Producto", "Disponible"}, 0
    );
    private JTable invTable = new JTable(invModel);

    private DefaultTableModel movModel = new DefaultTableModel(
        new String[]{"ID", "Producto", "Fecha", "Cantidad", "Tipo", "Motivo"}, 0
    );
    private JTable movTable = new JTable(movModel);

    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public InventoryPanel() {
        setLayout(new BorderLayout());

        // Panel central dividido: inventario arriba, movimientos abajo
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setTopComponent(new JScrollPane(invTable));
        split.setBottomComponent(new JScrollPane(movTable));
        split.setDividerLocation(180);
        add(split, BorderLayout.CENTER);

        // Botones
        JPanel btnPanel = new JPanel();
        JButton btnIn = new JButton("Registrar Entrada");
        JButton btnOut = new JButton("Registrar Salida");
        JButton btnRefresh = new JButton("Refrescar");

        btnIn.addActionListener(e -> showMovementForm("IN"));
        btnOut.addActionListener(e -> showMovementForm("OUT"));
        btnRefresh.addActionListener(e -> {
            loadInventory();
            loadMovements();
        });

        btnPanel.add(btnIn);
        btnPanel.add(btnOut);
        btnPanel.add(btnRefresh);
        add(btnPanel, BorderLayout.SOUTH);

        // Cargar datos iniciales
        loadInventory();
        loadMovements();
    }

    private void loadInventory() {
        try {
            List<Inventory> list = inventoryDao.listAll();
            invModel.setRowCount(0);
            for (Inventory inv : list) {
                Optional<Product> prod = productDao.findById(inv.getProductId());
                String name = prod.map(Product::getName).orElse("<desconocido>");
                invModel.addRow(new Object[]{
                    inv.getId(), name, inv.getAvailable()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(), "Error al cargar inventario",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMovements() {
        try {
            List<InventoryMovement> list = movementDao.listAll();
            movModel.setRowCount(0);
            for (InventoryMovement m : list) {
                Optional<Product> prod = productDao.findById(m.getProductId());
                String name = prod.map(Product::getName).orElse("<desconocido>");
                movModel.addRow(new Object[]{
                    m.getId(),
                    name,
                    m.getDate().format(DATE_FMT),
                    m.getQuantity(),
                    m.getType(),
                    m.getReason()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(), "Error al cargar movimientos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMovementForm(String type) {
        try {
            // Lista de productos para seleccionar
            List<Product> products = productDao.listAll();
            JComboBox<Product> cbProd = new JComboBox<>(products.toArray(new Product[0]));
            JTextField tfQty = new JTextField(10);
            JTextField tfReason = new JTextField(20);

            int opt = JOptionPane.showConfirmDialog(this,
                new Object[]{
                    "Producto:", cbProd,
                    "Cantidad:", tfQty,
                    "Motivo:", tfReason
                },
                ("IN".equals(type) ? "Registrar Entrada" : "Registrar Salida"),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            if (opt != JOptionPane.OK_OPTION) return;

            Product prod = (Product) cbProd.getSelectedItem();
            int qty = Integer.parseInt(tfQty.getText());
            String reason = tfReason.getText();
            LocalDateTime now = LocalDateTime.now();

            // Crear movimiento
            InventoryMovement mov = new InventoryMovement();
            mov.setProductId(prod.getId());
            mov.setDate(now);
            mov.setQuantity(qty);
            mov.setType(type);
            mov.setReason(reason);
            movementDao.create(mov);

            // Actualizar inventario
            Optional<Inventory> optInv = inventoryDao.findByProductId(prod.getId());
            int newAvail;
            if (optInv.isPresent()) {
                Inventory inv = optInv.get();
                newAvail = inv.getAvailable() + ("IN".equals(type) ? qty : -qty);
                inventoryDao.updateAvailable(prod.getId(), newAvail);
            } else if ("IN".equals(type)) {
                inventoryDao.create(new Inventory(0, prod.getId(), qty));
            }

            // Recargar tablas
            loadInventory();
            loadMovements();

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this,
                "La cantidad debe ser un número entero", "Error",
                JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(), "Error al registrar movimiento",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}

