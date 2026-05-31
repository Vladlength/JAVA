package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.GetScheduleRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.dao.ScheduleDAO;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.ArrayList;

public class GetScheduleHandler implements RequestHandler<GetScheduleRequest> {
    @Override
    public Response handle(GetScheduleRequest req) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            var list = new ScheduleDAO(conn).findByGroup(req.getGroup());
            return new DataResponse<>("OK", new ArrayList<>(list));
        }
    }
}
