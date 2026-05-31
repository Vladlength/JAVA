package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.CreateSubjectRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.SubjectDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;

public class CreateSubjectHandler implements RequestHandler<CreateSubjectRequest> {
    @Override
    public Response handle(CreateSubjectRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            int id = new SubjectDAO(conn).insert(req.getName(), req.getTeacherId());
            return new DataResponse<>("Предмет создан", id);
        }
    }
}
