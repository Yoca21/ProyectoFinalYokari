package com.mycompany.proyectofinalyokari.ui;

import com.mycompany.proyectofinalyokari.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 *
 * @author Yokari
 */
public class MainFrame extends JFrame {

    private User currentUser;

    public MainFrame(User user) {
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        setTitle("Sistema de Ventas — Usuario: "
                + currentUser.getName()
                + " (" + currentUser.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Barra de menú / toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JLabel lblUser = new JLabel("Bienvenido, "
                + currentUser.getName());
        toolbar.add(lblUser);
        toolbar.add(Box.createHorizontalGlue());
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener((ActionEvent e) -> {
            dispose();
            new LoginDialog().setVisible(true);
        });
        toolbar.add(btnLogout);
        add(toolbar, BorderLayout.NORTH);

        // Pestañas
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clientes", new ClientPanel());
        tabs.addTab("Productos", new ProductPanel());
        tabs.addTab("Inventario", new InventoryPanel());
        tabs.addTab("Facturas", new InvoicePanel());

        // Solo el admin ve la gestión de usuarios
        if ("admin".equals(currentUser.getRole())) {
            tabs.addTab("Usuarios", new UserPanel());
            JDialog dlg = new JDialog(this, "Acceso Admin", true);
            dlg.setLayout(new BorderLayout());
            dlg.add(new JLabel("Bienvenido, " + currentUser.getName(), SwingConstants.CENTER),
                    BorderLayout.CENTER);
            JButton btnOk = new JButton("OK");
            btnOk.addActionListener(e -> dlg.dispose());
            JPanel pnl = new JPanel();
            pnl.add(btnOk);
            dlg.add(pnl, BorderLayout.SOUTH);
            dlg.pack();
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }

        add(tabs, BorderLayout.CENTER);

        // Pie de página (opcional)
        JLabel status = new JLabel(" ");
        status.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(status, BorderLayout.SOUTH);
    }
}
