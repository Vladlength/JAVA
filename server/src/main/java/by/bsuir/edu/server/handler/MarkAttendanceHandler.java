package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Attendance;
import by.bsuir.edu.common.request.MarkAttendanceRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.AttendanceDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;

public class MarkAttendanceHandler implements RequestHandler<MarkAttendanceRequest> {
    @Override
    public Response handle(MarkAttendanceRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            Attendance a = new Attendance(0, req.getStudentId(), req.getSubjectId(),
                null, null, req.getDate(), req.getStatus());
            new AttendanceDAO(conn).insertOrUpdate(a);
            return new SuccessResponse("Посещаемость отмечена");
        }
    }
}
