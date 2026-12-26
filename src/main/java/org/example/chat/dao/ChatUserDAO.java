
package org.example.chat.dao;

import org.example.chat.model.ChatUser;
import org.example.database.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChatUserDAO {

    // Đăng ký tài khoản sinh viên
    public boolean registerStudent(
            String username,
            String password,
            String fullName,
            String email,
            String maSv
    ) {
        if (username == null || username.isBlank()
                || password == null || password.length() < 6
                || fullName == null || fullName.isBlank()
                || maSv == null || maSv.isBlank()) {
            return false;
        }

        String sql = """
                INSERT INTO chat_users
                (username, password_hash, full_name, email, role, ma_sv)
                VALUES (?, ?, ?, ?, 'STUDENT', ?)
                """;

        String passwordHash = BCrypt.hashpw(
                password, BCrypt.gensalt(12)
        );

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);
            ps.setString(3, fullName.trim());

            if (email == null || email.isBlank()) {
                ps.setNull(4, java.sql.Types.VARCHAR);
            } else {
                ps.setString(4, email.trim());
            }

            ps.setString(5, maSv.trim());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("Lỗi đăng ký: " + e.getMessage());
            return false;
        }
    }

    // Đăng nhập
    public ChatUser login(String username, String password) {

        String sql = """
                SELECT user_id, username, password_hash,
                       full_name, role, ma_sv
                FROM chat_users
                WHERE username = ?
                  AND account_status = 'ACTIVE'
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String passwordHash = rs.getString("password_hash");

                    if (BCrypt.checkpw(password, passwordHash)) {
                        return new ChatUser(
                                rs.getLong("user_id"),
                                rs.getString("username"),
                                rs.getString("full_name"),
                                rs.getString("role"),
                                rs.getString("ma_sv")
                        );
                    }
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Lỗi đăng nhập: " + e.getMessage());
        }

        return null;
    }

    // Kiểm tra tài khoản đã tồn tại
    public boolean usernameExists(String username) {

        String sql = """
                SELECT COUNT(*)
                FROM chat_users
                WHERE username = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra tài khoản: " + e.getMessage());
            return true;
        }
    }

    // Lấy danh sách người dùng đang hoạt động, trừ tài khoản hiện tại
    public List<ChatUser> getAllActiveUsers(long currentUserId) {

        List<ChatUser> users = new ArrayList<>();

        String sql = """
                SELECT user_id, username, full_name, role, ma_sv
                FROM chat_users
                WHERE account_status = 'ACTIVE'
                  AND user_id <> ?
                ORDER BY full_name ASC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, currentUserId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ChatUser user = new ChatUser(
                            rs.getLong("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("role"),
                            rs.getString("ma_sv")
                    );

                    users.add(user);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi tải danh sách người dùng: " + e.getMessage());
        }

        return users;
    }
}
