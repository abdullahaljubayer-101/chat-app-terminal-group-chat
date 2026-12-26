import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Start it with: java Client [address of the server] [port]
public class Client {

    public static void main(String[] args) {
        String address = args.length > 0 ? args[0] : "localhost";
        int port = Server.readPort(args, 1);

        try (Socket socket = new Socket(address, port);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

            if (chooseName(keyboard, reader, writer)) {
                System.out.println("You are in. Type a message and press Enter. Type bye to leave.\n");

                // Listens in the background, so you can type at any time.
                new Thread(() -> showMessages(reader)).start();
                sendTypedLines(keyboard, writer);
                System.exit(0);
            }
        } catch (IOException e) {
            System.out.println("Could not connect to " + address + ". Is the server running?");
            System.exit(1);
        }
    }

    // Asks again until the server likes the name. Gives false when there is nobody to ask any more.
    private static boolean chooseName(BufferedReader keyboard, BufferedReader reader, PrintWriter writer) throws IOException {
        while (true) {
            System.out.print("Your name: ");
            System.out.flush();
            String name = keyboard.readLine();

            if (name == null)
                return false;

            writer.println(name);
            String answer = reader.readLine();

            if (answer == null) {
                System.out.println("The server closed the chat.");
                return false;
            }

            if (answer.equals(ClientHandler.WELCOME))
                return true;

            System.out.println(answer);
        }
    }

    private static void sendTypedLines(BufferedReader keyboard, PrintWriter writer) throws IOException {
        String message;

        while ((message = keyboard.readLine()) != null) {
            writer.println(message);

            if (message.strip().equalsIgnoreCase("bye"))
                return;
        }
    }

    private static void showMessages(BufferedReader reader) {
        try {
            String message;

            while ((message = reader.readLine()) != null)
                System.out.println(message);
        } catch (IOException e) {
            // The connection broke, which is the same as the server closing.
        }

        System.out.println("\nThe server closed the chat.");
        System.exit(0);
    }
}
