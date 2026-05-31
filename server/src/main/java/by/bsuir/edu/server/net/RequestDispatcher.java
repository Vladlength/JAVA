package by.bsuir.edu.server.net;
import by.bsuir.edu.common.request.*;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.handler.*;
import java.util.HashMap;
import java.util.Map;

/** Maps request types to handlers (Strategy + Chain of Responsibility). */
public class RequestDispatcher {
    private final Map<Class<? extends Request>, RequestHandler<?>> handlers = new HashMap<>();

    @SuppressWarnings("unchecked")
    public RequestDispatcher() {
        handlers.put(LoginRequest.class,               new LoginHandler());
        handlers.put(GetStudentsRequest.class,         new GetStudentsHandler());
        handlers.put(CreateStudentRequest.class,       new CreateStudentHandler());
        handlers.put(UpdateStudentRequest.class,       new UpdateStudentHandler());
        handlers.put(GetSubjectsRequest.class,         new GetSubjectsHandler());
        handlers.put(CreateSubjectRequest.class,       new CreateSubjectHandler());
        handlers.put(AddGradeRequest.class,            new AddGradeHandler());
        handlers.put(GetGradesRequest.class,           new GetGradesHandler());
        handlers.put(GetGradesBySubjectRequest.class,  new GetGradesBySubjectHandler());
        handlers.put(MarkAttendanceRequest.class,      new MarkAttendanceHandler());
        handlers.put(GetAttendanceRequest.class,       new GetAttendanceHandler());
        handlers.put(GetPerformanceReportRequest.class,new GetPerformanceReportHandler());
        handlers.put(SendNotificationRequest.class,    new SendNotificationHandler());
        handlers.put(GetNotificationsRequest.class,    new GetNotificationsHandler());
        handlers.put(GetScheduleRequest.class,         new GetScheduleHandler());
        handlers.put(CreateScheduleRequest.class,      new CreateScheduleHandler());
        handlers.put(CreateUserRequest.class,          new CreateUserHandler());
        handlers.put(GetUsersRequest.class,            new GetUsersHandler());
    }

    @SuppressWarnings("unchecked")
    public Response dispatch(Request request) {
        try {
            RequestHandler<Request> handler = (RequestHandler<Request>) handlers.get(request.getClass());
            if (handler == null)
                return new ErrorResponse("Нет обработчика для " + request.getClass().getSimpleName());
            return handler.handle(request);
        } catch (Exception e) {
            return new ErrorResponse(e.getMessage() != null ? e.getMessage() : "Внутренняя ошибка сервера");
        }
    }
}
