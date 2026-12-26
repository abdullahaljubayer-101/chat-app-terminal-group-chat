import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Looks after one person in the chat.
public class ClientHandler implements Runnable {

    // The server answers with this when a name is fine.
    public static final String WELCOME = "WELCOME";

    private static final int MAX_NAME_LENGTH = 20;

    // Many threads use this list at the same time, so it has to be a thread-safe one.
    private static final List<ClientHandler> PEOPLE = new CopyOnWriteArrayList<>();

    private final Socket socket;
    private PrintWriter writer;
    private String name;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);

            if (!askName(reader))
                return;

            announce(name + " joined the chat.");
            String message;

            while ((message = reader.readLine()) != null)
                sendToOthers(name + ": " + message);
        } catch (IOException e) {
            // The connection broke, which is the same as leaving.
        } finally {
            if (PEOPLE.remove(this))
                announce(name + " left the chat.");
        }
    }

    // Reads names until one is fine. Gives false when the person leaves before that.
    private boolean askName(BufferedReader reader) throws IOException {
        String wanted;

        while ((wanted = reader.readLine()) != null) {
            String problem = join(this, wanted.strip());

            if (problem == null)
                return true;

            writer.println(problem);
        }

        return false;
    }

    // Only one thread at a time, so two people can't take the same name in the same moment.
    // Gives null when the person is in, or the reason why not.
    private static synchronized String join(ClientHandler person, String wanted) {
        if (wanted.isEmpty() || wanted.length() > MAX_NAME_LENGTH || wanted.contains(":"))
            return "Please use 1 to " + MAX_NAME_LENGTH + " characters, without a colon.";

        if (wanted.equalsIgnoreCase("server") || PEOPLE.stream().anyMatch(other -> other.name.equalsIgnoreCase(wanted)))
            return "That name is taken. Please choose another one.";

        person.name = wanted;
        person.writer.println(WELCOME);
        PEOPLE.add(person);
        return null;
    }

    private void announce(String text) {
        System.out.println(text);
        sendToOthers("SERVER: " + text);
    }

    private void sendToOthers(String text) {
        for (ClientHandler person : PEOPLE)
            if (person != this)
                person.writer.println(text);
    }
}
