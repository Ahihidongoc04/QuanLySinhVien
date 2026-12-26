
package org.example;

import org.example.view.ChatLoginFrame;

import javax.swing.SwingUtilities;

public class ChatTest {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ChatLoginFrame().setVisible(true);
        });
    }
}
