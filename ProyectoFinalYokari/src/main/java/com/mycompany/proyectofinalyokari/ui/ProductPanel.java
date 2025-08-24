package com.mycompany.proyectofinalyokari.ui;


import com.mycompany.proyectofinalyokari.dao.ProductDao;
import com.mycompany.proyectofinalyokari.model.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


/**
 *
 * @author Yokari
 */

public class ProductPanel extends JPanel {
    private static final int LOW_STOCK_THRESHOLD = 5;

    private ProductDao dao = new ProductDao();
    private DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Nombre", "Descripción", "Precio", "Stock"}, 0
    );
    private JTable table = new JTable(model);

    public ProductPanel() {
        setLayout(new BorderLayout());

        // Configurar renderer para resaltar stock bajo
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (col == 4) { // columna Stock
                    int stock = (int) model.getValueAt(row, col);
                    if (stock < LOW_STOCK_THRESHOLD) {
                        c.setBackground(new Color(255, 200, 200));
                    } else {
                        c.setBackground(isSelected ? tbl.getSelectionBackground() : tbl.getBackground());
                    }
                } else {
                    c.setBackground(isSelected ? tbl.getSelectionBackground() : tbl.getBackground());
                }
                return c;
            }
        });

        loadProducts();
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel de botones
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Agregar");
        JButton btnEdit = new JButton("Editar");
        JButton btnDelete = new JButton("Eliminar");
        JButton btnPrice = new JButton("Actualizar Precio");
        JButton btnStock = new JButton("Actualizar Stock");

        btnAdd.addActionListener(e -> showForm(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            Product p = new Product(
                (int) model.getValueAt(row, 0),
                (String) model.getValueAt(row, 1),
                (String) model.getValueAt(row, 2),
                (int) model.getValueAt(row, 3),
                (int) model.getValueAt(row, 4)
            );
            showForm(p);
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            int id = (int) model.getValueAt(row, 0);
            try {
                dao.delete(id);
                loadProducts();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPrice.addActionListener(e -> updatePrice());
        btnStock.addActionListener(e -> updateStock());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnPrice);
        btnPanel.add(btnStock);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadProducts() {
        try {
            List<Product> list = dao.listAll();
            model.setRowCount(0);
            for (Product p : list) {
                model.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    p.getPrice(),
                    p.getStock()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                                          "Error al cargar productos",
                                          JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showForm(Product p) {
        JTextField tfName = new JTextField(p != null ? p.getName() : "", 20);
        JTextField tfDesc = new JTextField(p != null ? p.getDescription() : "", 20);
        JTextField tfPrice = new JTextField(p != null ? String.valueOf(p.getPrice()) : "", 10);
        JTextField tfStock = new JTextField(p != null ? String.valueOf(p.getStock()) : "", 10);

        int opt = JOptionPane.showConfirmDialog(this, new Object[]{
            "Nombre:", tfName,
            "Descripción:", tfDesc,
            "Precio:", tfPrice,
            "Stock:", tfStock
        }, p == null ? "Agregar Producto" : "Editar Producto",
           JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opt == JOptionPane.OK_OPTION) {
            try {
                String name = tfName.getText();
                String desc = tfDesc.getText();
                int price = Integer.parseInt(tfPrice.getText());
                int stock = Integer.parseInt(tfStock.getText());

                if (p == null) {
                    dao.create(new Product(0, name, desc, price, stock));
                } else {
                    p.setName(name);
                    p.setDescription(desc);
                    p.setPrice(price);
                    p.setStock(stock);
                    dao.update(p);
                }
                loadProducts();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Precio y Stock deben ser números",
                                              "Error de formato", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                                              "Error al guardar producto",
                                              JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updatePrice() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        String current = String.valueOf(model.getValueAt(row, 3));
        String input = JOptionPane.showInputDialog(this,
            "Nuevo precio:", current);
        if (input == null) return;
        try {
            int price = Integer.parseInt(input);
            dao.updatePrice(id, price);
            loadProducts();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Formato de precio inválido",
                                          "Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                                          "Error al actualizar precio",
                                          JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStock() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        String current = String.valueOf(model.getValueAt(row, 4));
        String input = JOptionPane.showInputDialog(this,
            "Nuevo stock:", current);
        if (input == null) return;
        try {
            int stock = Integer.parseInt(input);
            dao.updateStock(id, stock);
            loadProducts();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Formato de stock inválido",
                                          "Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                                          "Error al actualizar stock",
                                          JOptionPane.ERROR_MESSAGE);
        }
    }
}

