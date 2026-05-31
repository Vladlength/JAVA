package by.bsuir.edu.client.net;
import by.bsuir.edu.common.request.Request;
import by.bsuir.edu.common.response.Response;
import java.io.*;
import java.net.Socket;

/** TCP connection to server using Java serialisation. Thread-safe via synchronized. */
public class ServerConnection implements AutoCloseable {
    private static final String DEFAULT_HOST = "localhost";
    private static final int    DEFAULT_PORT = 7777;

    private final Socket             socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream  in;

    public ServerConnection() throws Exception {
        this(DEFAULT_HOST, DEFAULT_PORT);
    }

    public ServerConnection(String host, int port) throws Exception {
        this.socket = new Socket(host, port);
        this.out    = new ObjectOutputStream(new BufferedOutputStream(socket.getOutputStream()));
        this.out.flush();  // flush header
        this.in     = new ObjectInputStream(new BufferedInputStream(socket.getInputStream()));
    }

    public synchronized Response send(Request request) throws Exception {
        out.writeObject(request);
        out.flush();
        out.reset();
        return (Response) in.readObject();
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    @Override
    public void close() throws Exception {
        try { in.close(); }  catch (Exception ignored) {}
        try { out.close(); } catch (Exception ignored) {}
        try { socket.close(); } catch (Exception ignored) {}
    }
}
