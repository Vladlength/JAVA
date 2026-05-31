package by.bsuir.edu.common.request;
public class GetAttendanceRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int studentId; private Integer subjectId;
    public GetAttendanceRequest() {}
    public GetAttendanceRequest(int studentId, Integer subjectId){
        this.studentId=studentId; this.subjectId=subjectId;
    }
    public int getStudentId()     { return studentId; }
    public Integer getSubjectId() { return subjectId; }
}
