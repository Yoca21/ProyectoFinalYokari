package com.mycompany.proyectofinalyokari.ui;

/**
 *
 * @author Yokari
 */
import com.mycompany.proyectofinalyokari.model.User;
import com.mycompany.proyectofinalyokari.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class SignupDialog extends JDialog {
    private AuthService auth = new AuthService();

    public SignupDialog(Frame parent) {
        super(parent, "Registrarse", true);
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; p.add(new JLabel("Usuario:"), gbc);
        JTextField tfUser = new JTextField(15);
        gbc.gridx=1; p.add(tfUser, gbc);

        gbc.gridx=0; gbc.gridy=1; p.add(new JLabel("Contraseña:"), gbc);
        JPasswordField pfPass = new JPasswordField(15);
        gbc.gridx=1; p.add(pfPass, gbc);

        gbc.gridx=0; gbc.gridy=2; p.add(new JLabel("Confirmar:"), gbc);
        JPasswordField pfConf = new JPasswordField(15);
        gbc.gridx=1; p.add(pfConf, gbc);

        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2;
        JButton btn = new JButton("Crear cuenta");
        btn.addActionListener(this::onCreate);
        p.add(btn, gbc);

        add(p);
        pack();
        setLocationRelativeTo(getParent());
    }

    private void onCreate(ActionEvent e) {
        JPanel content = (JPanel)getContentPane();
        String u = ((JTextField)content.getComponent(1)).getText();
        String p = new String(((JPasswordField)content.getComponent(3)).getPassword());
        String c = new String(((JPasswordField)content.getComponent(5)).getPassword());
        if (!p.equals(c)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden","Error",JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            auth.register(u, p, "vendedor");  // por defecto rol vendedor
            JOptionPane.showMessageDialog(this, "Cuenta creada!","Éxito",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
