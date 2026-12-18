package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/salud_vital";
    private static final String USER = "root"; // Cambiar según tu configuración
    private static final String PASSWORD = ""; // Cambiar según tu configuración
    
    private static Connection connection = null;
    
    // Obtener conexión
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Conexión establecida correctamente");
            }
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver MySQL Connector/J", e);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo conectar a MySQL. Verifica que MySQL esté iniciado y que exista la base de datos salud_vital.", e);
        }
        return connection;
    }
    
    // Cerrar conexión
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexión cerrada correctamente");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión");
            e.printStackTrace();
        }
    }
    
    // Probar conexión
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (RuntimeException | SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
}