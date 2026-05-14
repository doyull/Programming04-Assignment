package com.chatserver;

import java.io.*;
import java.net.*;
import java.util.Scanner;
import javax.swing.*;
import java.awt.*;

public class Client {
  private static final String SERVER_ADDRESS  = "localhost";
  private static final int SERVER_PORT  = 8080;

  private static JFrame window;
  private static JTextArea chat;
  private static JTextField msgBox;
  private static JButton send;
  private String username;

  private PrintWriter out;
  private BufferedReader in;


public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> new Client().start());

}

private void sendMessage() {
    String text = msgBox.getText().trim();
    if (text.isEmpty() || out == null) return;
    out.println(text);
    printMessage(username + ": " + text);
    msgBox.setText("");
}

private void printMessage(String message) {
    chat.append(message + "\n");
    chat.setCaretPosition(chat.getDocument().getLength());
}

private void start() {
    window = new JFrame("Chat Server");
    window.setSize(1280, 720);
    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    window.getContentPane().setBackground(Color.decode("#23282d"));
    ((JPanel) window.getContentPane()).setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    chat = new JTextArea();
    chat.setBackground(Color.decode("#23282d"));
    chat.setForeground(Color.WHITE);
    chat.setLineWrap(true);


    // Bottom Panel
    JPanel bottomPanel = new JPanel(new BorderLayout());


    // Message Box
    msgBox = new JTextField() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.decode("#2e343a"));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 27, 27);
            super.paintComponent(g);
            g2.dispose();
        }
    };
    msgBox.setOpaque(false);
    msgBox.setBackground(new Color(0, 0, 0, 0));
    msgBox.setForeground(Color.WHITE);
    msgBox.setCaretColor(Color.WHITE);
    msgBox.setBorder(BorderFactory.createEmptyBorder(5, 25, 5, 25));
    msgBox.setText("Type a message ");


    // Send Button
    send = new JButton("Send") {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.decode("#16191c"));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 27, 27);
            super.paintComponent(g);
            g2.dispose();
        }
    };

    send.setOpaque(false);
    send.setContentAreaFilled(false);
    send.setBorderPainted(false);
    send.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    send.setForeground(Color.WHITE);


    bottomPanel.setBackground(Color.decode("#23282d"));
    bottomPanel.add(msgBox, BorderLayout.CENTER);
    bottomPanel.add(send, BorderLayout.EAST);

    window.add(bottomPanel, BorderLayout.SOUTH);
    window.add(chat);

    window.setVisible(true);

    try {

        Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
        // System.out.println("Connected");
        printMessage("Connected");

        // Input and output streams
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Thread to handle incoming messages
        new Thread(() -> {
            try {
                String serverResponse;
                while ((serverResponse = in.readLine()) != null) {
                    final String msg = serverResponse;
                    if (msg.contains("Enter your username")) {
                        SwingUtilities.invokeLater(() -> {
                            username = JOptionPane.showInputDialog(window, "Enter your username:");
                            if (username != null && !username.isBlank()) {
                                out.println(username);
                            }
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> printMessage(msg));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            }).start();
        
            send.addActionListener(e -> sendMessage());
            msgBox.addActionListener(e -> sendMessage()); // Enter key in text field

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
