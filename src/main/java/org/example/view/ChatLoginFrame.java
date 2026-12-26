
package org.example.view;

import org.example.chat.model.ChatUser;
import org.example.chat.view.ChatRegisterFrame;
import org.example.chat.view.ChatUserListFrame;

import javax.swing.*;
import java.awt.*;

public class ChatLoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();

    private final ChatUserDAO userDAO = new ChatUserDAO();

    public ChatLoginFrame() {

        setTitle("Đăng nhập Chat Online");
        setSize(400, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        panel.add(new JLabel("Tên đăng nhập:"));
        panel.add(txtUsername);

        panel.add(new JLabel("Mật khẩu:"));
        panel.add(txtPassword);

        JButton btnLogin = new JButton("Đăng nhập");
        JButton btnRegister = new JButton("Đăng ký");

        panel.add(btnLogin);
        panel.add(btnRegister);

        add(panel);

        btnLogin.addActionListener(e -> login());

        btnRegister.addActionListener(e -> {
            new ChatRegisterFrame().setVisible(true);
        });
    }

    private void login() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập tên đăng nhập và mật khẩu!"
            );

            return;
        }

        ChatUser user = userDAO.login(username, password);

        if (user != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Đăng nhập thành công!\n"
                            + "Xin chào: " + user.getFullName()
                            + "\nVai trò: " + user.getRole()
            );

            // Mở danh sách người dùng
            new ChatUserListFrame(user).setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Tên đăng nhập hoặc mật khẩu không chính xác!"
            );
        }
    }
}
