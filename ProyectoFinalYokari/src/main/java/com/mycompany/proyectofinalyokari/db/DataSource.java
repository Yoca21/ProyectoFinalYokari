package com.mycompany.proyectofinalyokari.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DataSource {

    private static final String URL = "jdbc:sqlite:app.db";
    private static boolean initialized = false;
  

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);

        // solo la primera vez creamos las tablas
        if (!initialized) {
            initializeSchema(conn);
            initialized = true;
        }
        return conn;
    }

    // Se utilizará una base de datos local con sqlLite para evitar la necesidad
    // de conectar con un servidor externo, TODO: preguntar si es necesario un servidor real
    private static void initializeSchema(Connection conn) throws SQLException {
        String[] ddls = {
            // Usuarios y autenticación
            "CREATE TABLE IF NOT EXISTS users ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  name TEXT UNIQUE NOT NULL,"
            + "  password TEXT NOT NULL,"
            + "  role TEXT NOT NULL,"
            + "  locked INTEGER DEFAULT 0,"
            + "  attempts INTEGER DEFAULT 0"
            + ");",
            // Clientes
            "CREATE TABLE IF NOT EXISTS clients ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  name TEXT NOT NULL,"
            + "  email TEXT,"
            + "  tel TEXT"
            + ");",
            // Productos
            "CREATE TABLE IF NOT EXISTS products ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  name TEXT NOT NULL,"
            + "  description TEXT,"
            + "  price INTEGER NOT NULL,"
            + "  stock INTEGER NOT NULL"
            + ");",
            // Inventario: cantidad disponible por producto
            "CREATE TABLE IF NOT EXISTS inventory ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  product_id INTEGER NOT NULL UNIQUE,"
            + "  available INTEGER NOT NULL,"
            + "  FOREIGN KEY(product_id) REFERENCES products(id)"
            + ");",
            // Movimientos de inventario (entrada/salida)
            "CREATE TABLE IF NOT EXISTS inventory_movements ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  product_id INTEGER NOT NULL,"
            + "  date TEXT NOT NULL,"
            + "  quantity INTEGER NOT NULL,"
            + "  type TEXT NOT NULL," // 'IN' o 'OUT'
            + "  reason TEXT,"
            + "  FOREIGN KEY(product_id) REFERENCES products(id)"
            + ");",
            // Facturas
            "CREATE TABLE IF NOT EXISTS invoices ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  date TEXT NOT NULL,"
            + "  client_id INTEGER NOT NULL,"
            + "  FOREIGN KEY(client_id) REFERENCES clients(id)"
            + ");",
            // Detalle de cada factura
            "CREATE TABLE IF NOT EXISTS invoice_details ("
            + "  id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "  invoice_id INTEGER NOT NULL,"
            + "  product_id INTEGER NOT NULL,"
            + "  quantity INTEGER NOT NULL,"
            + "  price INTEGER NOT NULL," // precio al momento de la venta
            + "  FOREIGN KEY(invoice_id) REFERENCES invoices(id),"
            + "  FOREIGN KEY(product_id) REFERENCES products(id)"
            + ");"
        };

        try (Statement st = conn.createStatement()) {
            for (String ddl : ddls) {
                st.execute(ddl);
            }
        }

        try (Statement st = conn.createStatement()) {
            // comprueba si hay ya algún usuario
            ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM users");
            if (rs.next() && rs.getInt("total") == 0) {
                // si no hay, crea uno por defecto se crea un usuario administrador
                st.executeUpdate(
                        "INSERT INTO users (name,password,role) VALUES ("
                        + "'admin','admin','admin')"
                );
            }
        }
    }
}
