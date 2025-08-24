/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectofinalyokari;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import com.mycompany.proyectofinalyokari.db.DataSource;
import com.mycompany.proyectofinalyokari.ui.LoginDialog;

/**
 *
 * @author garza
 */

/**
 * Punto de entrada de la aplicación.
 * Inicializa la base de datos y muestra el diálogo de login.
 */
public class ProyectoFinalYokari {
    public static void main(String[] args) {
        try {
            // Inicializar esquema y conexión a SQLite
            DataSource.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                null,
                "Error al inicializar la base de datos: " + e.getMessage(),
                "Error Crítico",
                JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }

        // Lanzar GUI en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog();
            login.setVisible(true);
        });
    }
}



