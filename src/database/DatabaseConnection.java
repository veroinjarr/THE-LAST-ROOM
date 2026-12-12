package database;

import exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Membuat koneksi JDBC ke MySQL menggunakan konfigurasi eksternal. */
public final class DatabaseConnection {
    private DatabaseConnection() { }

    /**
     * Membuka koneksi MySQL.
     * Konfigurasi dapat diberikan melalui properti JVM atau environment variable.
     * @return koneksi aktif yang harus ditutup oleh pemanggil
     * @throws DatabaseException jika konfigurasi atau koneksi gagal
     */
    public static Connection getConnection() {
        String url = setting("thelastroom.db.url", "THELASTROOM_DB_URL",
                "jdbc:mysql://localhost:3306/the_last_room?useSSL=false&serverTimezone=Asia/Jakarta");
        String user = setting("thelastroom.db.user", "THELASTROOM_DB_USER", "root");
        String password = setting("thelastroom.db.password", "THELASTROOM_DB_PASSWORD", "");
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            throw new DatabaseException("Koneksi database gagal. Periksa MySQL, Connector/J, dan konfigurasi koneksi.", ex);
        }
    }
    private static String setting(String property, String env, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(env);
        return value == null || value.isBlank() ? fallback : value;
    }
}
