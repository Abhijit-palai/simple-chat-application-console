import java.io.*;
import java.net.*;

public class ChatClient {
    private static final String SERVER_ADDRESS = "localhost"; // Change if server is remote
    private static final int SERVER_PORT = 1234;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT)) {
            System.out.println("✅ Connected to Chat Server!");

            // For reading from server
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // For sending messages to server
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // For user input
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));

            // Thread to listen to server messages
            new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println(response);
                        // If server is asking for username, immediately read user input
                        if (response.startsWith("Enter your username")) {
                            try {
                                String name = userInput.readLine();
                                out.println(name);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                } catch (IOException e) {
                    System.out.println("⚠️ Connection closed.");
                }
            }).start();

            // Main thread to send messages
            String input;
            while ((input = userInput.readLine()) != null) {
                out.println(input);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
