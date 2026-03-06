package uz.dasturlash.authtest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChatMessageService {
    public void saveMessage(String fromPhone, String toPhone, String body, String timeText) throws SQLException {
        String sql = """
                INSERT INTO messages(from_phone, to_phone, body, time_text)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fromPhone);
            statement.setString(2, toPhone);
            statement.setString(3, body);
            statement.setString(4, timeText);
            statement.executeUpdate();
        }
    }

    public List<StoredMessage> loadConversation(String me, String other) throws SQLException {
        String sql = """
                SELECT from_phone, to_phone, body, COALESCE(time_text, '') AS time_text
                FROM messages
                WHERE (from_phone = ? AND to_phone = ?)
                   OR (from_phone = ? AND to_phone = ?)
                ORDER BY created_at ASC, id ASC
                """;
        List<StoredMessage> rows = new ArrayList<>();
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, me);
            statement.setString(2, other);
            statement.setString(3, other);
            statement.setString(4, me);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new StoredMessage(
                            resultSet.getString("from_phone"),
                            resultSet.getString("to_phone"),
                            resultSet.getString("body"),
                            resultSet.getString("time_text")
                    ));
                }
            }
        }
        return rows;
    }

    public record StoredMessage(String fromPhone, String toPhone, String body, String timeText) {
    }
}
