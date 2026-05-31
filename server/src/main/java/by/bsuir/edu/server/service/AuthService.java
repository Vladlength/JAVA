package by.bsuir.edu.server.service;
import by.bsuir.edu.common.dto.AuthData;
import by.bsuir.edu.common.model.User;
import by.bsuir.edu.server.dao.UserDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import by.bsuir.edu.server.exception.AuthException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.sql.Connection;

public class AuthService {
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthData authenticate(String login, String password) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            User user = new UserDAO(conn).findByLogin(login);
            if (user == null) throw new AuthException("Пользователь не найден");
            if (!encoder.matches(password, user.getPasswordHash()))
                throw new AuthException("Неверный пароль");
            return new AuthData(user.getId(), user.getLogin(), user.getRole(), user.getStudentId());
        }
    }

    public static String hashPassword(String raw) { return encoder.encode(raw); }
}
