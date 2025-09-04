// ioPort.java
import java.io.*;
import java.net.*;

public class ioPort {
    private int connector;
    private int portNumber;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String lastMessage;

    public ioPort(int connector) {
        this.connector = connector;
        this.portNumber = Config.getPort(connector);
    }

    // Client-side init (Main connects to Device’s server)
    public void initAsClient() throws IOException {
        this.socket = new Socket("localhost", portNumber);
        setupStreams();
        System.out.println("Main connected to device on port " + portNumber);
    }

    // Device-side init (wait for Main to connect)
    public void initAsServer() throws IOException {
        ServerSocket serverSocket = new ServerSocket(portNumber);
        System.out.println("Device listening on port " + portNumber + "...");
        this.socket = serverSocket.accept();
        setupStreams();
        System.out.println("Device accepted connection on port " + portNumber);
    }

    private void setupStreams() throws IOException {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    // Send string
    public void send(String msg) {
        out.println(msg);
    }

    // Get string (consume)
    public String get() {
        updateFromSocket();
        String msg = lastMessage;
        lastMessage = null;
        return msg;
    }

    // Read string (peek)
    public String read() {
        updateFromSocket();
        return lastMessage;
    }

    private void updateFromSocket() {
        try {
            if (in.ready()) {
                lastMessage = in.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}