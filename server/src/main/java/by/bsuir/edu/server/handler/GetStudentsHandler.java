package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Student;
import by.bsuir.edu.common.request.GetStudentsRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.StudentDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.io.Serializable;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class GetStudentsHandler implements RequestHandler<GetStudentsRequest> {
    @Override
    public Response handle(GetStudentsRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            List<Student> list = req.getGroup() == null
                ? new StudentDAO(conn).findAll()
                : new StudentDAO(conn).findByGroup(req.getGroup());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
