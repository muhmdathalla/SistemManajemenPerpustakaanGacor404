package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Singleton untuk koneksi MySQL (JDBC).
 */
public final class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/perpustakaan_gacor404?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        // Singleton: konstruktor privat
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException ex) {
            showError("Driver MySQL tidak ditemukan.\n"
                    + "Tambahkan mysql-connector-j ke Libraries project NetBeans.\n"
                    + "Detail: " + ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal terhubung ke database.\n"
                    + "Pastikan MySQL berjalan dan schema sudah di-import.\n"
                    + "Detail: " + ex.getMessage());
        }
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ex) {
                showError("Gagal menutup koneksi: " + ex.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    public boolean testConnection() {
        Connection conn = getConnection();
        return conn != null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                null,
                message,
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
