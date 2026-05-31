package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.GetAttendanceRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.AttendanceDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetAttendanceHandler implements RequestHandler<GetAttendanceRequest> {
    @Override
    public Response handle(GetAttendanceRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = new AttendanceDAO(conn).findByStudent(req.getStudentId(), req.getSubjectId());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
