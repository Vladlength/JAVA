package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Student;
import by.bsuir.edu.common.request.CreateStudentRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.StudentDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;

public class CreateStudentHandler implements RequestHandler<CreateStudentRequest> {
    @Override
    public Response handle(CreateStudentRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            Student s = new Student(0, req.getFirstName(), req.getLastName(),
                req.getPatronymic(), req.getGroup(), true);
            int id = new StudentDAO(conn).insert(s);
            return new DataResponse<>("Учащийся добавлен", id);
        }
    }
}
