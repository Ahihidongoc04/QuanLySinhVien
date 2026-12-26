
package org.example.chat.view;

import org.example.chat.model.ChatUser;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChatUserListFrame extends JFrame {

    private final ChatUser currentUser;
    private final ChatUserDAO userDAO = new ChatUserDAO();

    private final DefaultListModel<ChatUser> listModel =
            new DefaultListModel<>();

    private final JList<ChatUser> userList =
            new JList<>(listModel);

    public ChatUserListFrame(ChatUser currentUser) {
        this.currentUser = currentUser;

        setTitle("Danh sách người dùng - " + currentUser.getFullName());
        setSize(450, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("CHỌN NGƯỜI MUỐN TRÒ CHUYỆN");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        userList.setFont(new Font("Arial", Font.PLAIN, 15));
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Hiển thị tên và vai trò
        userList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof ChatUser user) {
                    setText(user.getFullName() + " - " + user.getRole());
                }

                return this;
            }
        });

        JButton btnRefresh = new JButton("Làm mới");
        JButton btnChat = new JButton("Trò chuyện");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnChat);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(userList), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadUsers());
        btnChat.addActionListener(e -> openChat());

        userList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openChat();
                }
            }
        });

        loadUsers();
    }

    private void loadUsers() {
        listModel.clear();

        List<ChatUser> users =
                userDAO.getAllActiveUsers(currentUser.getUserId());

        for (ChatUser user : users) {
            listModel.addElement(user);
        }

        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chưa có người dùng nào khác!"
            );
        }
    }

    private void openChat() {
        ChatUser selectedUser = userList.getSelectedValue();

        if (selectedUser == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một người để trò chuyện!"
            );
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Bạn đã chọn: " + selectedUser.getFullName()
                        + "\nBước tiếp theo sẽ kết nối chức năng chat riêng."
        );
    }
}
