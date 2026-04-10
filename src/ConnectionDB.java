import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
 
// OOP: Encapsulation — la URL de conexión es private.
// Nadie de fuera construye URLs JDBC manualmente; solo llaman a getConnection().
public class ConnectionDB {
 
    // Ruta relativa para que funcione en cualquier máquina del grupo
    private static final String DB_URL = "jdbc:sqlite:DATABASE.db";
 
    private ConnectionDB() {} // clase de utilidad, no se instancia
 
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
 
    public static void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println(conn != null
                ? "✅ Conexión exitosa."
                : "❌ Conexión fallida.");
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}