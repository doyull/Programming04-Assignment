package com.chatserver;

import java.io.*;
import java.net.*;
import java.util.Scanner;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;

public class Client {
  private static final String SERVER_ADDRESS  = "localhost";
  private int SERVER_PORT;

  private static JFrame window;
  private static JTextArea chat;
  private static JTextField msgBox;
  private static JButton send;
  private String username;

  private PrintWriter out;
  private BufferedReader in;
  private Socket socket;


public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> new Client().start());

}
/**
 * Method to process users message and broadcast it to the server
 */
private void sendMessage() {
    String text = msgBox.getText();
    if (text.isEmpty() || out == null) return;
    out.println(text);
    printMessage(username + ": " + text);
    msgBox.setText("");
}

private void printMessage(String message) {
    chat.append(message + "\n");
    chat.setCaretPosition(chat.getDocument().getLength());
}

private boolean sendActive = false;


private JDialog createDialog(String title) {
    JDialog dialog = new JDialog(window, title, true);
    dialog.setSize(400, 200);
    dialog.setLocationRelativeTo(window);
    dialog.setLayout(new BorderLayout());
    return dialog;
}

private JPanel createPanel() {
    JPanel panel = new JPanel(new BorderLayout(0, 8));
    panel.setBackground(Color.decode("#23282d"));
    panel.setBorder(BorderFactory.createEmptyBorder(30, 20, 35, 20));
    return panel;
}

/**
 * Method to create a customised dialog box for clients to connect to a certain port
 * 
 * @return
 */
private int showPortDialog() {
    JDialog dialog = createDialog("Connect to server");

    int[] result = {-1};

    JPanel panel = createPanel();

    JLabel label = new JLabel("Enter server port: ");
    label.setForeground(Color.WHITE);

    JTextField field = new JTextField("");
    field.setBackground(Color.decode("#2e343a"));
    field.setForeground(Color.WHITE);
    field.setCaretColor(Color.WHITE);
    field.setPreferredSize(new Dimension(field.getPreferredSize().width, 30));
    field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    field.setMinimumSize(new Dimension(0, 30));
    field.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

    JButton confirm = new JButton("Connect");
    confirm.setBackground(Color.decode("#2f8759"));
    confirm.setForeground(Color.WHITE);
    confirm.setFocusPainted(false);
    confirm.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    Runnable submit = () -> {
        try {
            int port = Integer.parseInt(field.getText().trim());
            if (port < 1 || port > 65535) throw new NumberFormatException();
            result[0] = port;
            dialog.dispose();
        } catch (NumberFormatException e) {
            label.setText("Enter a valid port (1-65535)");
            label.setForeground(Color.RED);
        }
    };

    confirm.addActionListener(e -> submit.run());
    field.addActionListener(e -> submit.run());

    JPanel wrapper = new JPanel(new BorderLayout(0, 8));
    wrapper.setBackground(Color.decode("#23282d"));
    wrapper.add(label, BorderLayout.NORTH);
    wrapper.add(field, BorderLayout.CENTER);

    panel.add(wrapper, BorderLayout.NORTH);
    panel.add(confirm, BorderLayout.CENTER);

    dialog.add(panel);
    dialog.setVisible(true);

    return result[0];
}

/**
 * Method to create a customised dialog box for users to enter a username
 * 
 * @return
 */
private String showUsernameDialog() {

    JDialog dialog = createDialog("Enter username");

    String[] result = {null};

    JPanel panel = createPanel();

    JLabel label = new JLabel("Enter your username:");
    label.setForeground(Color.WHITE);
    

    JTextField field = new JTextField();
    field.setBackground(Color.decode("#2e343a"));
    field.setForeground(Color.WHITE);
    field.setCaretColor(Color.WHITE);
    field.setPreferredSize(new Dimension(field.getPreferredSize().width, 30));
    field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    field.setMinimumSize(new Dimension(0, 30));
    field.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

    JPanel wrapper = new JPanel(new BorderLayout(0, 8));
    wrapper.setBackground(Color.decode("#23282d"));
    wrapper.add(label, BorderLayout.NORTH);
    wrapper.add(field, BorderLayout.CENTER);
    

    JButton confirm = new JButton("Join");
    confirm.setBackground(Color.decode("#2f8759"));
    confirm.setForeground(Color.WHITE);
    confirm.setFocusPainted(false);
    confirm.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


    Runnable submit = () -> {
        String text = field.getText().trim();
        if (!text.isBlank()) {
            result[0] = text;
            dialog.dispose();
        } else {
            label.setText("Username cannot be empty!");
            label.setForeground(Color.RED);
        }
    };

    confirm.addActionListener(e -> submit.run());
    field.addActionListener(e -> submit.run());

    panel.add(wrapper, BorderLayout.NORTH);
    panel.add(confirm, BorderLayout.CENTER);

    dialog.add(panel);
    dialog.setVisible(true);

    return result[0];
}

private void start() {

    window = new JFrame("Chat Server");
    window.setSize(1280, 720);
    window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    window.addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosing(WindowEvent e) {
            try {
                if (out != null) out.close();
                if (in != null) in.close();
                if (socket != null) socket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            } 
            System.exit(0);
        }
    });
    window.getContentPane().setBackground(Color.decode("#23282d"));
    ((JPanel) window.getContentPane()).setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    chat = new JTextArea();
    chat.setBackground(Color.decode("#23282d"));
    chat.setOpaque(false);
    chat.setForeground(Color.WHITE);
    chat.setLineWrap(true);

    JPanel bottomPanel = new JPanel(new BorderLayout());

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
    msgBox.setText("Type a message...");
    msgBox.addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            if (msgBox.getText().equals("Type a message...")) {
                msgBox.setText("");
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (msgBox.getText().isBlank()) {
                msgBox.setText("Type a message...");
            }
        }
    });

    send = new JButton() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(sendActive ? Color.decode("#2f8759") : Color.decode("#16191c"));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 27, 27);

            Icon icon = getIcon();
            if (icon != null) {
                int x = (getWidth() - icon.getIconWidth()) / 2;
                int y = (getHeight() - icon.getIconHeight()) / 2;
                icon.paintIcon(this, g2, x, y);
            }

            g2.dispose();
        }
    };


    send.setOpaque(false);
    send.setContentAreaFilled(false);
    send.setBorderPainted(false);
    send.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    send.setForeground(Color.WHITE);
    send.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            sendActive = true;
            send.repaint();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            sendActive = false;
            send.repaint();
        }
    });
    
    send.setFocusPainted(false);
    send.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    Image img = new ImageIcon(getClass().getResource("/icons/send.png")).getImage();
    Image scaled = img.getScaledInstance(24, 24, Image.SCALE_SMOOTH);
    send.setIcon(new ImageIcon(scaled));

    bottomPanel.setBackground(Color.decode("#23282d"));
    bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
    bottomPanel.add(msgBox, BorderLayout.CENTER);
    bottomPanel.add(send, BorderLayout.EAST);

    window.add(bottomPanel, BorderLayout.SOUTH);

    JPanel chatPanel = new RoundedPanel(20,Color.decode("#2e343a"));
    chatPanel.setLayout(new BorderLayout());
    chatPanel.add(new JScrollPane(chat) {{
         setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
         setOpaque(false);
         getViewport().setOpaque(false);
    }}, BorderLayout.CENTER);
    window.add(chatPanel, BorderLayout.CENTER);
    window.setVisible(true);

    try {

        SERVER_PORT = showPortDialog();
        if (SERVER_PORT == -1) { System.exit(0); }
        socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
        // System.out.println("Connected");
        printMessage("Connected");

        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));


        /**
         * Thread for server to process user input such as username
         */
        new Thread(() -> {
            try {
                String serverResponse;
                while ((serverResponse = in.readLine()) != null) {
                    final String msg = serverResponse;
                    if (msg.contains("Enter your username")) {
                        SwingUtilities.invokeLater(() -> {
                            while (username == null || username.isBlank()) {
                                username = showUsernameDialog();

                                if (username == null) {
                                    JOptionPane.showMessageDialog(window, "Username cannot be empty");
                                }
                            }

                            out.println(username);
                            
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> printMessage(msg));
                    }
                }
            } catch (SocketException e) {
            } catch (IOException e) {
                e.printStackTrace();
            }
            }).start();
        
            send.addActionListener(e -> sendMessage());
            msgBox.addActionListener(e -> sendMessage());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color colour;

        public RoundedPanel(int radius, Color colour) {
            this.radius = radius;
            this.colour = colour;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(colour);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

}