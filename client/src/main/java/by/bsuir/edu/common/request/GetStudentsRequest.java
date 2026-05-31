package by.bsuir.edu.common.request;
public class GetStudentsRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String group; // null = all
    public GetStudentsRequest() {}
    public GetStudentsRequest(String group) { this.group = group; }
    public String getGroup() { return group; }
}
