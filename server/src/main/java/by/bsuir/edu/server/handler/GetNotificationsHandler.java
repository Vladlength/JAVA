package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.GetNotificationsRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.NotificationDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetNotificationsHandler implements RequestHandler<GetNotificationsRequest> {
    @Override
    public Response handle(GetNotificationsRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = new NotificationDAO(conn).findByStudent(req.getStudentId());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
