package by.bsuir.edu.common.request;
public class GetScheduleRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String group;
    public GetScheduleRequest() {}
    public GetScheduleRequest(String group){ this.group=group; }
    public String getGroup(){ return group; }
}
