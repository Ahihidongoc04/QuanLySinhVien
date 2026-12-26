
package org.example.chat.client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;

    public interface MessageListener {
        void onMessageReceived(String message);
    }

    public void connect(String host, int port,
                        MessageListener listener) throws IOException {

        socket = new Socket(host, port);

        output = new PrintWriter(
                new OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8
                ),
                true
        );

        input = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        Thread receiver = new Thread(() -> {
            try {
                String message;

                while ((message = input.readLine()) != null) {
                    listener.onMessageReceived(message);
                }

            } catch (IOException e) {
                listener.onMessageReceived(
                        "Đã mất kết nối với máy chủ."
                );
            }
        });

        receiver.setDaemon(true);
        receiver.start();
    }

    public void sendMessage(String message) {
        if (output != null) {
            output.println(message);
        }
    }

    public void disconnect() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
