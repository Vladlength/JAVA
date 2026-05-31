package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Notification;
import by.bsuir.edu.common.request.SendNotificationRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.NotificationDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.time.LocalDateTime;

public class SendNotificationHandler implements RequestHandler<SendNotificationRequest> {
    @Override
    public Response handle(SendNotificationRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            Notification n = new Notification(0, req.getTargetStudentId(), "teacher",
                req.getMessage(), LocalDateTime.now(), false);
            new NotificationDAO(conn).insert(n);
            return new SuccessResponse("Уведомление отправлено");
        }
    }
}
