package uz.dasturlash.authtest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthService {
    public void register(String fullName, String phoneNumber, String password) throws SQLException {
        String sql = "INSERT INTO users(full_name, username, phone_number, password) VALUES (?, ?, ?, ?)";
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, phoneNumber);
            statement.setString(3, phoneNumber);
            statement.setString(4, password);
            statement.executeUpdate();
        }
    }

    public void registerLegacy(String username, String password) throws SQLException {
        register(null, username, password);
    }

    public boolean login(String phoneNumber, String password) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE (phone_number = ? OR username = ?) AND password = ?";
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phoneNumber);
            statement.setString(2, phoneNumber);
            statement.setString(3, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public List<ContactInfo> getAllContactsExceptPhone(String currentPhone) throws SQLException {
        String sql = """
                SELECT
                    COALESCE(full_name, phone_number, username) AS display_name,
                    COALESCE(phone_number, username) AS phone
                FROM users
                WHERE COALESCE(phone_number, username) <> ?
                ORDER BY id DESC
                """;
        List<ContactInfo> contacts = new ArrayList<>();

        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, currentPhone);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    contacts.add(new ContactInfo(
                            resultSet.getString("display_name"),
                            resultSet.getString("phone")
                    ));
                }
            }
        }
        return contacts;
    }

    public record ContactInfo(String fullName, String phoneNumber) {
    }
}
