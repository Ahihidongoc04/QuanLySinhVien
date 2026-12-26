
package org.example.chat.view;
import org.example.chat.dao.ChatUserDAO;
import javax.swing.*;
import java.awt.*;

public class ChatRegisterFrame extends JFrame {

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JTextField txtFullName = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtMaSv = new JTextField();

    private final ChatUserDAO userDAO = new ChatUserDAO();

    public ChatRegisterFrame() {
        setTitle("Đăng ký Chat Online");
        setSize(420, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        panel.add(new JLabel("Tên đăng nhập:"));
        panel.add(txtUsername);

        panel.add(new JLabel("Mật khẩu:"));
        panel.add(txtPassword);

        panel.add(new JLabel("Họ và tên:"));
        panel.add(txtFullName);

        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);

        panel.add(new JLabel("Mã sinh viên:"));
        panel.add(txtMaSv);

        JButton btnRegister = new JButton("Đăng ký");
        JButton btnCancel = new JButton("Đóng");

        panel.add(btnRegister);
        panel.add(btnCancel);

        add(panel);

        btnRegister.addActionListener(e -> register());
        btnCancel.addActionListener(e -> dispose());
    }

    private void register() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String maSv = txtMaSv.getText().trim();

        if (username.isEmpty() || password.isEmpty()
                || fullName.isEmpty() || maSv.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập đầy đủ tên đăng nhập, mật khẩu, họ tên và mã sinh viên!"
            );
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(
                    this,
                    "Mật khẩu phải có ít nhất 6 ký tự!"
            );
            return;
        }

        if (userDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tên đăng nhập đã tồn tại!"
            );
            return;
        }

        boolean success = userDAO.registerStudent(
                username, password, fullName, email, maSv
        );

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Đăng ký thành công! Bạn có thể đăng nhập."
            );
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Đăng ký thất bại. Hãy kiểm tra mã sinh viên đã tồn tại trong hệ thống chưa, hoặc email đã được sử dụng."
            );
        }
    }
}
