package com.mycompany.proyectofinalyokari.ui;

import com.mycompany.proyectofinalyokari.model.User;
import com.mycompany.proyectofinalyokari.service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 *
 * @author Yokari
 */
/**
 * Diálogo para que el usuario cambie su contraseña.
 */
public class ChangePasswordDialog extends JDialog {
    private AuthService authService = new AuthService();
    private User currentUser;

    public ChangePasswordDialog(Frame parent, User user) {
        super(parent, "Cambiar Contraseña", true);
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblCurrent = new JLabel("Contraseña actual:");
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(lblCurrent, gbc);

        JPasswordField pfCurrent = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(pfCurrent, gbc);

        JLabel lblNew = new JLabel("Nueva contraseña:");
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(lblNew, gbc);

        JPasswordField pfNew = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(pfNew, gbc);

        JLabel lblConfirm = new JLabel("Confirmar nueva:");
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(lblConfirm, gbc);

        JPasswordField pfConfirm = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(pfConfirm, gbc);

        JButton btnSave = new JButton("Guardar");
        btnSave.addActionListener(this::onSave);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(btnSave, gbc);

        add(panel);
        pack();
        setLocationRelativeTo(getParent());
    }

    private void onSave(ActionEvent e) {
        String oldPwd = new String(((JPasswordField)((JPanel)getContentPane())
            .getComponent(1)).getPassword());
        String newPwd = new String(((JPasswordField)((JPanel)getContentPane())
            .getComponent(3)).getPassword());
        String confirm = new String(((JPasswordField)((JPanel)getContentPane())
            .getComponent(5)).getPassword());
        if (!newPwd.equals(confirm)) {
            JOptionPane.showMessageDialog(this,
                "La nueva contraseña y la confirmación no coinciden.",
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            authService.changePassword(currentUser, oldPwd, newPwd);
            JOptionPane.showMessageDialog(this,
                "Contraseña cambiada exitosamente.",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

