package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.GetGradesBySubjectRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.GradeDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetGradesBySubjectHandler implements RequestHandler<GetGradesBySubjectRequest> {
    @Override
    public Response handle(GetGradesBySubjectRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = new GradeDAO(conn).findBySubject(req.getSubjectId());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
