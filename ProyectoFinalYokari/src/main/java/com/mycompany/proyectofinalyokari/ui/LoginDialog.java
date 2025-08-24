package com.mycompany.proyectofinalyokari.ui;

import com.mycompany.proyectofinalyokari.dao.UserDao;
import com.mycompany.proyectofinalyokari.model.User;
import com.mycompany.proyectofinalyokari.service.AuthService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author Yokari
 */
/**
 * Diálogo de login con estilo custom parecido al mockup.
 */
public class LoginDialog extends JDialog {

    private AuthService authService = new AuthService();

    public LoginDialog() {
        setUndecorated(true);
        setModal(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        titleBar.setOpaque(false);
        JButton btnClose = new JButton("X");
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(btnClose.getFont().deriveFont(Font.BOLD, 14f));
        btnClose.addActionListener(e -> dispose());
        titleBar.add(btnClose);
        add(titleBar, BorderLayout.NORTH);

        // Panel fondo con degradado
        GradientBackgroundPanel bg = new GradientBackgroundPanel();
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(30, 30, 30, 30));
        add(bg);

        // Panel blanco redondeado
        RoundedPanel form = new RoundedPanel(20, Color.white);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(20, 40, 20, 40));

        // Avatar
        try {
            Image img = ImageIO.read(getClass().getResource("/avatar.png"))
                    .getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            JLabel lblAvatar = new JLabel(new ImageIcon(img));
            lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
            form.add(lblAvatar);
        } catch (IOException | IllegalArgumentException ex) {
            // Si no encuentra avatar.png, simplemente ignora
        }
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        // Título
        JLabel lblTitle = new JLabel("User Login");
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, 20f));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(lblTitle);
        form.add(Box.createRigidArea(new Dimension(0, 20)));

        // Campos
        PlaceholderTextField tfUser = new PlaceholderTextField("Username");
        PlaceholderPasswordField pfPass = new PlaceholderPasswordField("Password");
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        form.add(tfUser);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(pfPass);
        form.add(Box.createRigidArea(new Dimension(0, 20)));

        // Botón Log In
        GradientButton btnLogin = new GradientButton("Log In");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin(tfUser.getText(), new String(pfPass.getPassword())));
        form.add(btnLogin);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        // Forget Password
        JLabel lblForgot = new JLabel("<HTML><U>Forget Password</U></HTML>");
        lblForgot.setForeground(Color.GRAY);
        lblForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblForgot.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSignUp = new JLabel("<HTML><U>Sign Up</U></HTML>");
        lblSignUp.setForeground(Color.ORANGE);
        lblSignUp.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblSignUp.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblForgot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 1) Pedir el nombre de usuario
                String username = JOptionPane.showInputDialog(
                        LoginDialog.this,
                        "Introduce tu nombre de usuario:",
                        "Recuperar contraseña",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (username == null || username.isBlank()) {
                    return;
                }

                try {
                    // 2) Buscar el usuario en la BD
                    Optional<User> opt = new UserDao().findByName(username);
                    if (opt.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                LoginDialog.this,
                                "Usuario no encontrado.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }
                    User user = opt.get();

                    // 3) Mostrar el ChangePasswordDialog
                    //ChangePasswordDialog dlg = new ChangePasswordDialog(null, user);
                    //dlg.setVisible(true);
                    System.out.println("Mostrando panel para cambio de contraseña");

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            LoginDialog.this,
                            "Error de base de datos: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
        form.add(lblForgot);

        lblSignUp.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // new SignupDialog(null).setVisible(true);
                System.out.println("Abriendo ventana de Signup");
                Window parent = SwingUtilities.getWindowAncestor((Component) e.getSource());

                // Crea un JDialog modal
                JDialog dlg = new JDialog(parent, "Sign Up", Dialog.ModalityType.APPLICATION_MODAL);
                dlg.setLayout(new BorderLayout());

                // Mensaje centrado
                dlg.add(new JLabel("Sign Up", SwingConstants.CENTER), BorderLayout.CENTER);

                // Botón OK
                JButton btnOk = new JButton("OK");
                btnOk.addActionListener(ev -> dlg.dispose());
                JPanel pnl = new JPanel();
                pnl.add(btnOk);
                dlg.add(pnl, BorderLayout.SOUTH);

                dlg.pack();
                dlg.setLocationRelativeTo(parent);
                dlg.setVisible(true);

            }
        });
        form.add(lblSignUp);

        // Añadir form al fondo
        bg.add(form, new GridBagConstraints());

        pack();
        setSize(400, 500);
        setLocationRelativeTo(null);
    }

    private void doLogin(String user, String pass) {
        try {
            User u = authService.login(user, pass);
            // Si llega aquí, login OK
            dispose();
            JOptionPane.showMessageDialog(null, "Bienvenido, " + u.getName());
            new MainFrame(u).setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginDialog().setVisible(true));
    }

    // Panel con degradado vertical
    private static class GradientBackgroundPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            Color start = new Color(255, 183, 77);
            Color end = new Color(233, 100, 101);
            GradientPaint gp = new GradientPaint(
                    0, 0, start,
                    0, getHeight(), end
            );
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // Panel blanco con bordes redondeados
    private static class RoundedPanel extends JPanel {

        private int arc;
        private Color bg;

        public RoundedPanel(int arc, Color bg) {
            this.arc = arc;
            this.bg = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Campo con placeholder
    private static class PlaceholderTextField extends JTextField {

        private String placeholder;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.GRAY);
                g2.drawString(placeholder, 5, getHeight() / 2 + 5);
                g2.dispose();
            }
        }
    }

    // PasswordField con placeholder
    private static class PlaceholderPasswordField extends JPasswordField {

        private String placeholder;

        public PlaceholderPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0 && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.GRAY);
                g2.drawString(placeholder, 5, getHeight() / 2 + 5);
                g2.dispose();
            }
        }
    }

    // Botón con degradado horizontal
    private static class GradientButton extends JButton {

        public GradientButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setForeground(Color.white);
            setFont(getFont().deriveFont(Font.BOLD, 14f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            Color c1 = new Color(255, 183, 77);
            Color c2 = new Color(233, 100, 101);
            GradientPaint gp = new GradientPaint(
                    0, 0, c1,
                    getWidth(), 0, c2
            );
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            super.paintComponent(g);
        }
    }
}
