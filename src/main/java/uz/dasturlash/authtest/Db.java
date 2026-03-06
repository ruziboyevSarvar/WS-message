package uz.dasturlash.authtest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Db {
    private static final String URL = config("DB_URL", "db.url", "jdbc:postgresql://localhost:5432/Foundation");
    private static final String USER = config("DB_USER", "db.user", "b7_Joins");
    private static final String PASSWORD = config("DB_PASSWORD", "db.password", "b7_Joins");

    private Db() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() {
        String createSql = """
                CREATE TABLE IF NOT EXISTS users (
                    id BIGSERIAL PRIMARY KEY,
                    full_name VARCHAR(255),
                    username VARCHAR(255) UNIQUE,
                    phone_number VARCHAR(255) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    created_at TIMESTAMP DEFAULT NOW()
                );
                """;
        String alterFullNameSql = "ALTER TABLE users ADD COLUMN IF NOT EXISTS full_name VARCHAR(255)";
        String alterPhoneSql = "ALTER TABLE users ADD COLUMN IF NOT EXISTS phone_number VARCHAR(255)";
        String fillPhoneFromUsernameSql = "UPDATE users SET phone_number = username WHERE phone_number IS NULL";
        String phoneUniqueIndexSql = "CREATE UNIQUE INDEX IF NOT EXISTS idx_users_phone_number_unique ON users(phone_number)";
        String createMessagesSql = """
                CREATE TABLE IF NOT EXISTS messages (
                    id BIGSERIAL PRIMARY KEY,
                    from_phone VARCHAR(255) NOT NULL,
                    to_phone VARCHAR(255) NOT NULL,
                    body TEXT NOT NULL,
                    time_text VARCHAR(16),
                    created_at TIMESTAMP DEFAULT NOW()
                );
                """;
        String messagesPairIndexSql = "CREATE INDEX IF NOT EXISTS idx_messages_pair_created_at ON messages(from_phone, to_phone, created_at)";
        String messagesPairRevIndexSql = "CREATE INDEX IF NOT EXISTS idx_messages_pair_rev_created_at ON messages(to_phone, from_phone, created_at)";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createSql);
            statement.execute(alterFullNameSql);
            statement.execute(alterPhoneSql);
            statement.execute(fillPhoneFromUsernameSql);
            statement.execute(phoneUniqueIndexSql);
            statement.execute(createMessagesSql);
            statement.execute(messagesPairIndexSql);
            statement.execute(messagesPairRevIndexSql);
        } catch (SQLException e) {
            System.err.println("DB init xatosi: " + e.getMessage());
            System.err.println("DB ulanish sozlamalari: url=" + URL + ", user=" + USER);
            System.err.println("DB_URL / DB_USER / DB_PASSWORD env yoki -Ddb.url -Ddb.user -Ddb.password orqali to'g'ri qiymat bering.");
        }
    }

    private static String config(String envKey, String propKey, String defaultValue) {
        String prop = System.getProperty(propKey);
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return defaultValue;
    }
}
