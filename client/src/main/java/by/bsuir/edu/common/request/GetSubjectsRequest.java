package by.bsuir.edu.common.request;
public class GetSubjectsRequest extends Request {
    private static final long serialVersionUID = 1L;
    private Integer teacherId; // null = all
    public GetSubjectsRequest() {}
    public GetSubjectsRequest(Integer teacherId) { this.teacherId = teacherId; }
    public Integer getTeacherId() { return teacherId; }
}
