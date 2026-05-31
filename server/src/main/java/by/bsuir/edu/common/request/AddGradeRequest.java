package by.bsuir.edu.common.request;
import java.time.LocalDate;
public class AddGradeRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int studentId, subjectId, value;
    private String gradeType, comment;
    private LocalDate date;
    public AddGradeRequest() {}
    public AddGradeRequest(int studentId,int subjectId,int value,String gradeType,LocalDate date,String comment){
        this.studentId=studentId;this.subjectId=subjectId;this.value=value;
        this.gradeType=gradeType;this.date=date;this.comment=comment;
    }
    public int getStudentId()     { return studentId; }
    public int getSubjectId()     { return subjectId; }
    public int getValue()         { return value; }
    public String getGradeType()  { return gradeType; }
    public LocalDate getDate()    { return date; }
    public String getComment()    { return comment; }
}
