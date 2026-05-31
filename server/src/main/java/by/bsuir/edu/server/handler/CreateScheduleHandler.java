package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.model.Schedule;
import by.bsuir.edu.common.request.CreateScheduleRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.ScheduleDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;

public class CreateScheduleHandler implements RequestHandler<CreateScheduleRequest> {
    @Override
    public Response handle(CreateScheduleRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            Schedule sc = new Schedule(0, req.getGroup(), req.getSubjectId(), null, null,
                req.getDayOfWeek(), req.getTimeSlot(), req.getRoom());
            new ScheduleDAO(conn).insert(sc);
            return new SuccessResponse("Занятие добавлено в расписание");
        }
    }
}
