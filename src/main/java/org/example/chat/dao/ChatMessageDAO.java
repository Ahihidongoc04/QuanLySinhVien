
package org.example.chat.dao;

import org.example.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChatMessageDAO {

    public boolean saveMessage(long conversationId,
                               long senderId,
                               String content) {

        String sql = """
                INSERT INTO chat_messages
                (conversation_id, sender_id, message_content)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, conversationId);
            ps.setLong(2, senderId);
            ps.setString(3, content);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getMessageHistory(long conversationId) {

        List<String> messages = new ArrayList<>();

        String sql = """
                SELECT u.full_name, m.message_content, m.sent_at
                FROM chat_messages m
                JOIN chat_users u ON m.sender_id = u.user_id
                WHERE m.conversation_id = ?
                ORDER BY m.message_id ASC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, conversationId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("full_name");
                    String content = rs.getString("message_content");
                    Timestamp time = rs.getTimestamp("sent_at");

                    messages.add("[" + time + "] "
                            + name + ": " + content);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }
}
