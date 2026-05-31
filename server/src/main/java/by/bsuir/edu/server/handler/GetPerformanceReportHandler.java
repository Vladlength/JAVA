package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.GetPerformanceReportRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.service.PerformanceService;
import java.util.ArrayList;

public class GetPerformanceReportHandler implements RequestHandler<GetPerformanceReportRequest> {
    private final PerformanceService service = new PerformanceService();
    @Override
    public Response handle(GetPerformanceReportRequest req) throws Exception {
        var list = service.generateReport(req.getGroup());
        return new DataResponse<>("OK", new ArrayList<>(list));
    }
}
