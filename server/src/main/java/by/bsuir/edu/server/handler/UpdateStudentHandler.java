package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Student;
import by.bsuir.edu.common.request.UpdateStudentRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.StudentDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;

public class UpdateStudentHandler implements RequestHandler<UpdateStudentRequest> {
    @Override
    public Response handle(UpdateStudentRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            Student s = new Student(req.getStudentId(), req.getFirstName(), req.getLastName(),
                req.getPatronymic(), req.getGroup(), req.isActive());
            new StudentDAO(conn).update(s);
            return new SuccessResponse("Данные учащегося обновлены");
        }
    }
}
