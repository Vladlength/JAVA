package by.bsuir.edu.server.config;
import java.io.*;
import java.util.Properties;
import java.util.logging.Logger;

/** Singleton — loads server.properties once, thread-safe double-checked locking. */
public final class ServerConfig {
    private static final Logger LOG = Logger.getLogger(ServerConfig.class.getName());
    private static volatile ServerConfig instance;
    private final Properties properties = new Properties();

    private ServerConfig() {
        // Try external file first, then classpath
        File ext = new File("server.properties");
        try {
            InputStream is = ext.exists()
                ? new FileInputStream(ext)
                : ServerConfig.class.getClassLoader().getResourceAsStream("server.properties");
            if (is != null) {
                properties.load(is);
                is.close();
                LOG.info("Конфигурация загружена: " + (ext.exists() ? ext.getAbsolutePath() : "classpath"));
            } else {
                LOG.warning("server.properties не найден, используются значения по умолчанию.");
            }
        } catch (IOException e) {
            LOG.severe("Ошибка загрузки конфигурации: " + e.getMessage());
        }
    }

    public static ServerConfig getInstance() {
        if (instance == null) {
            synchronized (ServerConfig.class) {
                if (instance == null) instance = new ServerConfig();
            }
        }
        return instance;
    }

    public String get(String key, String def) {
        return properties.getProperty(key, def);
    }

    public int getInt(String key, int def) {
        try { return Integer.parseInt(get(key, String.valueOf(def))); }
        catch (NumberFormatException e) { return def; }
    }
}
