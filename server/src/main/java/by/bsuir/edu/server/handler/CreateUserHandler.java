package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.User;
import by.bsuir.edu.common.request.CreateUserRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.UserDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import by.bsuir.edu.server.service.AuthService;
import java.sql.Connection;

public class CreateUserHandler implements RequestHandler<CreateUserRequest> {
    @Override
    public Response handle(CreateUserRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            UserDAO dao = new UserDAO(conn);
            if (dao.findByLogin(req.getLogin()) != null)
                return new ErrorResponse("Пользователь с таким логином уже существует");
            String hash = AuthService.hashPassword(req.getPassword());
            User u = new User(0, req.getLogin(), hash, req.getRole(), req.getStudentId());
            dao.insert(u);
            return new SuccessResponse("Пользователь создан");
        }
    }
}
