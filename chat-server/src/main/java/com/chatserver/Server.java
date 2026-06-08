package com.chatserver;

import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Scanner;

public class Server {
    private int SERVER_PORT;
    private static final String LOG_FILE = "chat-log.txt";

    public static void log(String message) {
        System.out.println(message);
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
            BufferedWriter bw = new BufferedWriter(fw)) {
                bw.write(message);
                bw.newLine();
            } catch (IOException e) {
                e.printStackTrace();
            }
    }
    private static CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    public static CopyOnWriteArrayList<String> usernames = new CopyOnWriteArrayList<>();
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int port = -1;
        while (port == -1) {
            System.out.println("Enter port to run server on: ");
            String input = scanner.nextLine().trim();
            try {
                int parsed = Integer.parseInt(input);
                if (parsed < 1 || parsed > 65535) throw new NumberFormatException();
                port = parsed;
            } catch (NumberFormatException e) {
                System.out.println("Invalid port, must be between 1 and 65535.");
            }
        }

        final int SERVER_PORT = port;
        try {
            ServerSocket serverSocket = new ServerSocket(SERVER_PORT);
            log("Server is running and waiting for connections");
            System.out.println("Server is running and waiting for connections");

            new Thread(() -> {
                while (true) {
                    String serverMessage = scanner.nextLine();
                    broadcast("[Server]: " + serverMessage, null);
                }
            }).start();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                log("New client connected: " + clientSocket);
                System.out.println("New client connected: " + clientSocket);

                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e ) {
            e.printStackTrace();
        }
    }

    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket clientSocket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;

            try {
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {
            try {

                while (true) { 

                out.println("Enter your username: ");
                username = in.readLine();
                
                if (!usernames.contains(username)) {

                    usernames.add(username);

                    log("User " + username + " connected.");
                    System.out.println("User " + username + " connected.");
                    broadcast("User " + username + " connected.", this);

                    out.println("Welcome to the chat, " + username);
                    out.println("Type a message");

                    break;
                }
                else {
                    out.println("Username already taken.");
                }
                
                }

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    System.out.println("[" + username + "]: " + inputLine);
                    log("[" + username + "]: " + inputLine);
                    broadcast("[" + username + "]: " + inputLine, this);
                }

            }  catch (IOException e) {
                if (e instanceof SocketException) {
                } else {
                    e.printStackTrace();
                }

            } finally {
                clients.remove(this);
                usernames.remove(username);
                System.out.println("User " + username + " disconnected.");
                log("User " + username + " disconnected.");
                broadcast("User " + username + " disconnected.", null);
                try {
                    in.close();
                    out.close();
                    clientSocket.close();
                } catch (IOException e){
                    e.printStackTrace();
                }
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }
    }
}
