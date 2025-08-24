package com.mycompany.proyectofinalyokari.ui;


import com.mycompany.proyectofinalyokari.model.User;
import com.mycompany.proyectofinalyokari.service.AuthService;
import com.mycompany.proyectofinalyokari.dao.UserDao;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


/**
 *
 * @author Yokari
 */

/**
 * Panel para administración de usuarios (sólo para rol 'admin').
 */
public class UserPanel extends JPanel {
    private AuthService authService = new AuthService();
    private UserDao userDao = new UserDao();

    private DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Usuario", "Rol", "Bloqueado", "Intentos"}, 0
    );
    private JTable table = new JTable(model);

    public UserPanel() {
        setLayout(new BorderLayout());

        // Carga inicial de usuarios
        loadUsers();
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Botones CRUD
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Agregar");
        JButton btnEditRole = new JButton("Editar Rol");
        JButton btnUnlock = new JButton("Desbloquear");
        JButton btnDelete = new JButton("Eliminar");
        
        btnAdd.addActionListener(e -> showAddDialog());
        btnEditRole.addActionListener(e -> showEditRoleDialog());
        btnUnlock.addActionListener(e -> unlockSelected());
        btnDelete.addActionListener(e -> deleteSelected());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEditRole);
        btnPanel.add(btnUnlock);
        btnPanel.add(btnDelete);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        try {
            List<User> users = userDao.listAll();
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[]{
                    u.getId(),
                    u.getName(),
                    u.getRole(),
                    u.isLocked(),
                    u.getAttempts()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddDialog() {
        JTextField tfUser = new JTextField(15);
        JPasswordField pfPass = new JPasswordField(15);
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"admin","vendedor"});
        
        int opt = JOptionPane.showConfirmDialog(
            this,
            new Object[]{"Usuario:", tfUser, "Contraseña:", pfPass, "Rol:", cbRole},
            "Agregar Usuario",
            JOptionPane.OK_CANCEL_OPTION
        );
        if (opt != JOptionPane.OK_OPTION) return;
        try {
            authService.register(tfUser.getText(), new String(pfPass.getPassword()), cbRole.getSelectedItem().toString());
            loadUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditRoleDialog() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        String currentRole = (String) model.getValueAt(row, 2);
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"admin","vendedor"});
        cbRole.setSelectedItem(currentRole);
        int opt = JOptionPane.showConfirmDialog(
            this,
            new Object[]{"Nuevo rol:", cbRole},
            "Editar Rol",
            JOptionPane.OK_CANCEL_OPTION
        );
        if (opt != JOptionPane.OK_OPTION) return;
        try {
            authService.assignRole(id, cbRole.getSelectedItem().toString());
            loadUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void unlockSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        try {
            authService.unlockUser(id);
            loadUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Eliminar usuario?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            userDao.delete(id);
            loadUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

