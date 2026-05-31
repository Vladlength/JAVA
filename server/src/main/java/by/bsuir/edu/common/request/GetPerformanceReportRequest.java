package by.bsuir.edu.common.request;
public class GetPerformanceReportRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String group; // null = all groups
    public GetPerformanceReportRequest() {}
    public GetPerformanceReportRequest(String group){ this.group=group; }
    public String getGroup(){ return group; }
}
