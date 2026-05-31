package by.bsuir.edu.server.net;
import by.bsuir.edu.common.request.Request;
import by.bsuir.edu.common.response.Response;
import java.io.*;
import java.net.Socket;
import java.util.logging.Logger;

/** Handles one client connection in a dedicated thread.
 *  Uses Java serialisation (ObjectInputStream / ObjectOutputStream). */
public class ClientHandler implements Runnable {
    private static final Logger LOG = Logger.getLogger(ClientHandler.class.getName());
    private final Socket socket;
    private final RequestDispatcher dispatcher;

    public ClientHandler(Socket socket, RequestDispatcher dispatcher) {
        this.socket = socket;
        this.dispatcher = dispatcher;
    }

    @Override
    public void run() {
        String addr = socket.getInetAddress().getHostAddress();
        LOG.info("Клиент подключён: " + addr);
        try (Socket s = socket;
             ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(s.getOutputStream()));
             ObjectInputStream  in  = new ObjectInputStream(new BufferedInputStream(s.getInputStream()))) {
            out.flush(); // flush header immediately
            while (!s.isClosed()) {
                Object obj = in.readObject();
                if (!(obj instanceof Request request)) break;
                Response response = dispatcher.dispatch(request);
                out.writeObject(response);
                out.flush();
                out.reset(); // prevent memory leak on repeated sends
            }
        } catch (EOFException | java.net.SocketException ignored) {
            // client disconnected normally
        } catch (Exception e) {
            LOG.warning("Ошибка для клиента " + addr + ": " + e.getMessage());
        } finally {
            LOG.info("Клиент отключён: " + addr);
        }
    }
}
