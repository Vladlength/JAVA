package by.bsuir.edu.common.model;
import java.io.Serializable;
import java.time.LocalDate;
public class Grade implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id,studentId,subjectId,value;
    private String subjectName,studentName,gradeType,comment;
    private LocalDate date;
    public Grade() {}
    public Grade(int id,int studentId,int subjectId,String subjectName,String studentName,
                 int value,String gradeType,LocalDate date,String comment){
        this.id=id;this.studentId=studentId;this.subjectId=subjectId;
        this.subjectName=subjectName;this.studentName=studentName;
        this.value=value;this.gradeType=gradeType;this.date=date;this.comment=comment;
    }
    public int getId()             { return id; }
    public int getStudentId()      { return studentId; }
    public int getSubjectId()      { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public String getStudentName() { return studentName; }
    public int getValue()          { return value; }
    public String getGradeType()   { return gradeType; }
    public LocalDate getDate()     { return date; }
    public String getComment()     { return comment; }
    public void setId(int v)       { id=v; }
    public void setStudentId(int v){ studentId=v; }
    public void setSubjectId(int v){ subjectId=v; }
    public void setSubjectName(String v){ subjectName=v; }
    public void setStudentName(String v){ studentName=v; }
    public void setValue(int v)    { value=v; }
    public void setGradeType(String v){ gradeType=v; }
    public void setDate(LocalDate v){ date=v; }
    public void setComment(String v){ comment=v; }
}
