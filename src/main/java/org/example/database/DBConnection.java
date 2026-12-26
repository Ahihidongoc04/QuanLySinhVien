
package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/quanlysinhvien?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";

    private static final String USER = "root";

    // Nhập mật khẩu root MySQL bạn vừa thiết lập
    private static final String PASSWORD = "Sv2026@123";

    public static Connection getConnection() {

        try {
            Connection connection = DriverManager.getConnection(
                    URL,
                    USER,
                    PASSWORD
            );

            System.out.println("Ket noi MySQL thanh cong!");

            return connection;

        } catch (SQLException e) {

            System.out.println("Ket noi MySQL that bai!");

            e.printStackTrace();

            return null;
        }
    }
}
