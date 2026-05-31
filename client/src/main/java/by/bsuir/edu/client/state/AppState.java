package by.bsuir.edu.client.state;
import by.bsuir.edu.client.net.ServerConnection;
import by.bsuir.edu.common.dto.AuthData;

/** Singleton — holds auth data and server connection for the current session. */
public final class AppState {
    private static volatile AppState instance;
    private AuthData authData;
    private ServerConnection connection;

    private AppState() {}

    public static AppState getInstance() {
        if (instance == null) {
            synchronized (AppState.class) {
                if (instance == null) instance = new AppState();
            }
        }
        return instance;
    }

    public AuthData getAuthData()                  { return authData; }
    public void setAuthData(AuthData d)            { this.authData = d; }
    public ServerConnection getConnection()        { return connection; }
    public void setConnection(ServerConnection c)  { this.connection = c; }

    public boolean isAdmin()   { return authData != null && authData.getRole().name().equals("ADMIN"); }
    public boolean isTeacher() { return authData != null && authData.getRole().name().equals("TEACHER"); }
    public boolean isStudent() { return authData != null && authData.getRole().name().equals("STUDENT"); }

    public void logout() {
        authData = null;
        if (connection != null) {
            try { connection.close(); } catch (Exception ignored) {}
            connection = null;
        }
    }
}
