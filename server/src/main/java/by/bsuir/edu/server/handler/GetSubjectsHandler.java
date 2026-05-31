package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Subject;
import by.bsuir.edu.common.request.GetSubjectsRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.SubjectDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetSubjectsHandler implements RequestHandler<GetSubjectsRequest> {
    @Override
    public Response handle(GetSubjectsRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = req.getTeacherId() == null
                ? new SubjectDAO(conn).findAll()
                : new SubjectDAO(conn).findByTeacher(req.getTeacherId());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
