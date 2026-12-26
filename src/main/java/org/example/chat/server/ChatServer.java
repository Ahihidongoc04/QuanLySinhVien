
package org.example.chat.server;

import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private static final int PORT = 5000;

    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    private static final ChatMessageDAO messageDAO =
            new ChatMessageDAO();

    public static void main(String[] args) {
        startServer();
    }

    public static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Chat Server đang chạy tại cổng " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();

                ClientHandler client = new ClientHandler(socket);
                clients.add(client);

                new Thread(client).start();
            }

        } catch (IOException e) {
            System.err.println("Lỗi Server: " + e.getMessage());
        }
    }

    private static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private PrintWriter output;
        private BufferedReader input;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                input = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                "UTF-8"
                        )
                );

                output = new PrintWriter(
                        new OutputStreamWriter(
                                socket.getOutputStream(),
                                "UTF-8"
                        ),
                        true
                );

                String message;

                while ((message = input.readLine()) != null) {

                    // Định dạng: userId|Nội dung tin nhắn
                    int separator = message.indexOf("|");

                    if (separator <= 0) {
                        continue;
                    }

                    long senderId;

                    try {
                        senderId = Long.parseLong(
                                message.substring(0, separator)
                        );
                    } catch (NumberFormatException e) {
                        continue;
                    }

                    String content = message.substring(separator + 1);

                    if (content.trim().isEmpty()) {
                        continue;
                    }

                    // Lưu tin nhắn vào MySQL
                    boolean saved = messageDAO.saveMessage(
                            senderId,
                            content
                    );

                    if (saved) {
                        String displayMessage = "Người dùng "
                                + senderId + ": " + content;

                        System.out.println(displayMessage);
                        broadcast(displayMessage);
                    } else {
                        sendMessage("Lỗi: Không thể lưu tin nhắn vào MySQL.");
                    }
                }

            } catch (IOException e) {
                System.out.println("Một người dùng đã ngắt kết nối.");
            } finally {
                clients.remove(this);

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        private void sendMessage(String message) {
            if (output != null) {
                output.println(message);
            }
        }
    }
}
