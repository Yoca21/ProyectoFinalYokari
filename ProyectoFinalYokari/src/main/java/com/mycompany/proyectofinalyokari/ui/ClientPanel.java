
package com.mycompany.proyectofinalyokari.ui;


import javax.swing.*;
import java.awt.*;
import com.mycompany.proyectofinalyokari.dao.ClientDao;
import com.mycompany.proyectofinalyokari.model.Client;
import javax.swing.table.DefaultTableModel;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;


/**
 *
 * @author Yokari
 */


public class ClientPanel extends JPanel {
    private ClientDao dao = new ClientDao();
    private DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nombre", "Email", "Tel"}, 0);
    private JTable table = new JTable(model);

    public ClientPanel() {
        setLayout(new BorderLayout());
        // Tabla de clientes
        loadClients();
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel de botones
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Agregar");
        JButton btnEdit = new JButton("Editar");
        JButton btnDelete = new JButton("Eliminar");
        JButton btnExport = new JButton("Exportar CSV");

        btnAdd.addActionListener(e -> showForm(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            Client c = new Client(
                (int) model.getValueAt(row, 0),
                (String) model.getValueAt(row, 1),
                (String) model.getValueAt(row, 2),
                (String) model.getValueAt(row, 3)
            );
            showForm(c);
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            int id = (int) model.getValueAt(row, 0);
            try {
                dao.delete(id);
                loadClients();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnExport.addActionListener(e -> exportCsv());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnExport);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadClients() {
        try {
            List<Client> list = dao.listAll();
            model.setRowCount(0);
            for (Client c : list) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getEmail(), c.getTel()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cargar clientes", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showForm(Client c) {
        JTextField tfName = new JTextField(c != null ? c.getName() : "", 20);
        JTextField tfEmail = new JTextField(c != null ? c.getEmail() : "", 20);
        JTextField tfTel = new JTextField(c != null ? c.getTel() : "", 20);

        int option = JOptionPane.showConfirmDialog(
            this,
            new Object[]{"Nombre:", tfName, "Email:", tfEmail, "Tel:", tfTel},
            c == null ? "Agregar Cliente" : "Editar Cliente",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option == JOptionPane.OK_OPTION) {
            try {
                if (c == null) {
                    dao.create(new Client(0, tfName.getText(), tfEmail.getText(), tfTel.getText()));
                } else {
                    c.setName(tfName.getText());
                    c.setEmail(tfEmail.getText());
                    c.setTel(tfTel.getText());
                    dao.update(c);
                }
                loadClients();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportCsv() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("clientes.csv"))) {
            pw.println("ID,Nombre,Email,Tel");
            for (int i = 0; i < model.getRowCount(); i++) {
                pw.printf("%d,%s,%s,%s%n",
                    model.getValueAt(i, 0),
                    model.getValueAt(i, 1),
                    model.getValueAt(i, 2),
                    model.getValueAt(i, 3)
                );
            }
            JOptionPane.showMessageDialog(this, "Archivo clientes.csv generado");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al exportar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
