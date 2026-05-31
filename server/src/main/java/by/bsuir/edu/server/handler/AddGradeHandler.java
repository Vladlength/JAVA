package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Grade;
import by.bsuir.edu.common.request.AddGradeRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.GradeDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;

public class AddGradeHandler implements RequestHandler<AddGradeRequest> {
    @Override
    public Response handle(AddGradeRequest req) throws Exception {
        if (req.getValue() < 1 || req.getValue() > 10)
            return new ErrorResponse("Оценка должна быть от 1 до 10");
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            Grade g = new Grade(0, req.getStudentId(), req.getSubjectId(), null, null,
                req.getValue(), req.getGradeType(), req.getDate(), req.getComment());
            new GradeDAO(conn).insert(g);
            return new SuccessResponse("Оценка добавлена");
        }
    }
}
