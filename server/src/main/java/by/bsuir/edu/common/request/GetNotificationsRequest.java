package by.bsuir.edu.common.request;
public class GetNotificationsRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int studentId;
    public GetNotificationsRequest() {}
    public GetNotificationsRequest(int studentId){ this.studentId=studentId; }
    public int getStudentId(){ return studentId; }
}
