import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final int PORT = 1234;  // Server port
    private static Set<PrintWriter> clientWriters = new HashSet<>();
    private static Map<Socket, String> clientNames = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("🚀 Chat Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("✅ New client connected: " + clientSocket);

                // Create a new thread for each client
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Thread to handle each client
    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Ask for username
                out.println("Enter your username: ");
                out.flush();   // force it to show in client console
                username = in.readLine();

                if (username == null || username.trim().isEmpty()) {
                    username = "Guest" + new Random().nextInt(1000);
                }

                synchronized (clientWriters) {
                    clientWriters.add(out);
                    clientNames.put(socket, username);
                }

                // Broadcast join message
                broadcast("🔔 " + username + " has joined the chat!");

                String message;
                while ((message = in.readLine()) != null) {
                    broadcast("[" + username + "]: " + message);
                }
            } catch (IOException e) {
                System.out.println("⚠️ Client disconnected.");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {}
                synchronized (clientWriters) {
                    clientWriters.remove(out);
                    broadcast("❌ " + username + " has left the chat.");
                }
            }
        }

        private void broadcast(String message) {
            synchronized (clientWriters) {
                for (PrintWriter writer : clientWriters) {
                    writer.println(message);
                }
            }
        }
    }
}
