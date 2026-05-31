package by.bsuir.edu.server.db;
import by.bsuir.edu.server.config.ServerConfig;
import java.sql.*;
import java.util.logging.Logger;

/** Singleton — manages JDBC connections to PostgreSQL. */
public final class DatabaseConnectionManager {
    private static final Logger LOG = Logger.getLogger(DatabaseConnectionManager.class.getName());
    private static volatile DatabaseConnectionManager instance;
    private final String url, user, password;

    private DatabaseConnectionManager() {
        ServerConfig cfg = ServerConfig.getInstance();
        this.url      = cfg.get("db.url",      "jdbc:postgresql://localhost:5432/edudb");
        this.user     = cfg.get("db.user",     "postgres");
        this.password = cfg.get("db.password", "postgres");
        // Load driver
        try { Class.forName("org.postgresql.Driver"); }
        catch (ClassNotFoundException e) { throw new RuntimeException("PostgreSQL driver not found", e); }
        LOG.info("DB настроена: " + url);
    }

    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) instance = new DatabaseConnectionManager();
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
