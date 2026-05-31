package by.bsuir.edu.common.request;
import java.time.LocalDate;
public class MarkAttendanceRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int studentId, subjectId;
    private LocalDate date; private String status;
    public MarkAttendanceRequest() {}
    public MarkAttendanceRequest(int studentId,int subjectId,LocalDate date,String status){
        this.studentId=studentId;this.subjectId=subjectId;this.date=date;this.status=status;
    }
    public int getStudentId()    { return studentId; }
    public int getSubjectId()    { return subjectId; }
    public LocalDate getDate()   { return date; }
    public String getStatus()    { return status; }
}
