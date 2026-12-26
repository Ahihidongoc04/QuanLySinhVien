package org.example.chat.view;

import org.example.chat.dao.ChatMessageDAO;
import org.example.chat.client.ChatClient;
import org.example.chat.model.ChatUser;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChatRoomFrame extends JFrame {

    private final ChatUser user;
    private final ChatClient client = new ChatClient();
    private final ChatMessageDAO messageDAO = new ChatMessageDAO();

    private final JTextArea txtMessages = new JTextArea();
    private final JTextField txtMessage = new JTextField();
    private final JTextField txtServer = new JTextField("localhost");

    private boolean connected = false;

    public ChatRoomFrame(ChatUser user) {
        this.user = user;

        setTitle("Chat Online - " + user.getFullName());
        setSize(650, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtMessages.setEditable(false);
        txtMessages.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton btnConnect = new JButton("Kết nối");
        JButton btnSend = new JButton("Gửi");

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        topPanel.add(
                new JLabel("Địa chỉ Server:"),
                BorderLayout.WEST
        );
        topPanel.add(txtServer, BorderLayout.CENTER);
        topPanel.add(btnConnect, BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        bottomPanel.add(txtMessage, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(txtMessages), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnConnect.addActionListener(e -> connectToServer());
        btnSend.addActionListener(e -> sendMessage());
        txtMessage.addActionListener(e -> sendMessage());

        // Tự động tải lịch sử tin nhắn
        loadMessageHistory();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                client.disconnect();
            }
        });
    }

    private void loadMessageHistory() {

        txtMessages.append("Đang tải lịch sử tin nhắn...\n");

        SwingWorker<List<String>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<String> doInBackground() {
                        return messageDAO.getMessageHistory();
                    }

                    @Override
                    protected void done() {
                        try {
                            List<String> messages = get();

                            txtMessages.setText("");

                            txtMessages.append(
                                    "===== LỊCH SỬ TIN NHẮN =====\n"
                            );

                            if (messages.isEmpty()) {
                                txtMessages.append(
                                        "Chưa có tin nhắn nào.\n"
                                );
                            } else {
                                for (String message : messages) {
                                    txtMessages.append(message + "\n");
                                }
                            }

                            txtMessages.append(
                                    "===== BẮT ĐẦU TRÒ CHUYỆN =====\n"
                            );

                        } catch (Exception e) {
                            txtMessages.append(
                                    "Không thể tải lịch sử: "
                                            + e.getMessage() + "\n"
                            );
                        }
                    }
                };

        worker.execute();
    }

    private void connectToServer() {

        if (connected) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bạn đã kết nối với Server rồi!"
            );
            return;
        }

        try {
            client.connect(
                    txtServer.getText().trim(),
                    5000,
                    message -> SwingUtilities.invokeLater(() -> {
                        txtMessages.append(message + "\n");
                    })
            );

            connected = true;
            txtMessages.append("Đã kết nối đến Server!\n");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kết nối: " + e.getMessage()
            );
        }
    }

    private void sendMessage() {

        String message = txtMessage.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        if (!connected) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng kết nối Server trước!"
            );
            return;
        }

        String data = user.getUserId() + "|" + message;

        client.sendMessage(data);

        txtMessage.setText("");
    }
}
