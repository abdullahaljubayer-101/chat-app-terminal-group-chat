import java.io.IOException;
import java.net.ServerSocket;

// Start it with: java Server [port]
public class Server {

    public static final int DEFAULT_PORT = 1234;

    public static void main(String[] args) {
        int port = readPort(args, 0);

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("The group chat is open. Press Ctrl+C to close it.\n");

            // Every person gets their own thread, so nobody has to wait for somebody else.
            while (true)
                new Thread(new ClientHandler(server.accept())).start();
        } catch (IOException e) {
            System.out.println("Could not open port " + port + ". Is another server already running?");
            System.exit(1);
        }
    }

    // The port is only needed when the normal one is already used by another program.
    public static int readPort(String[] args, int position) {
        if (args.length <= position)
            return DEFAULT_PORT;

        if (args[position].matches("[0-9]{1,5}")) {
            int port = Integer.parseInt(args[position]);

            if (port >= 1 && port <= 65535)
                return port;
        }

        System.out.println("The port must be a number from 1 to 65535.");
        System.exit(1);
        return 0;
    }
}
