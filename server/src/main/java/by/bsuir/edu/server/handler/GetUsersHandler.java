package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.GetUsersRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.UserDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetUsersHandler implements RequestHandler<GetUsersRequest> {
    @Override
    public Response handle(GetUsersRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = new UserDAO(conn).findByRole(req.getRoleFilter());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
