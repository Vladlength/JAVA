package by.bsuir.edu.server;
import by.bsuir.edu.server.config.ServerConfig;
import by.bsuir.edu.server.config.ThreadPoolManager;
import by.bsuir.edu.server.net.ClientHandler;
import by.bsuir.edu.server.net.RequestDispatcher;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Logger;

public class ServerMain {
    private static final Logger LOG = Logger.getLogger(ServerMain.class.getName());

    public static void main(String[] args) {
        ServerConfig cfg = ServerConfig.getInstance();
        int port = cfg.getInt("server.port", 7777);

        RequestDispatcher dispatcher = new RequestDispatcher();
        LOG.info("=================================================");
        LOG.info("  Сервер образовательной системы запускается...");
        LOG.info("  Порт: " + port);
        LOG.info("=================================================");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            LOG.info("Сервер запущен. Ожидание подключений...");
            while (!Thread.currentThread().isInterrupted()) {
                Socket client = serverSocket.accept();
                ThreadPoolManager.getInstance().getExecutorService()
                    .submit(new ClientHandler(client, dispatcher));
            }
        } catch (Exception e) {
            LOG.severe("Критическая ошибка сервера: " + e.getMessage());
        } finally {
            ThreadPoolManager.getInstance().shutdown();
        }
    }
}
