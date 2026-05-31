package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Grade;
import by.bsuir.edu.common.request.GetGradesRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.GradeDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetGradesHandler implements RequestHandler<GetGradesRequest> {
    @Override
    public Response handle(GetGradesRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = new GradeDAO(conn).findByStudent(req.getStudentId(), req.getSubjectId());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
