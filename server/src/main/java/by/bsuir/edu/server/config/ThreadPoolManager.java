package by.bsuir.edu.server.config;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Singleton — fixed thread pool for client handlers. */
public final class ThreadPoolManager {
    private static volatile ThreadPoolManager instance;
    private final ExecutorService executorService;

    private ThreadPoolManager() {
        int size = ServerConfig.getInstance().getInt("server.threads", 10);
        this.executorService = Executors.newFixedThreadPool(size);
    }

    public static ThreadPoolManager getInstance() {
        if (instance == null) {
            synchronized (ThreadPoolManager.class) {
                if (instance == null) instance = new ThreadPoolManager();
            }
        }
        return instance;
    }

    public ExecutorService getExecutorService() { return executorService; }

    public void shutdown() { executorService.shutdown(); }
}
