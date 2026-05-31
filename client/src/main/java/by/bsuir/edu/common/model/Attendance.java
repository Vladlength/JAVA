package by.bsuir.edu.common.model;
import java.io.Serializable;
import java.time.LocalDate;
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id,studentId,subjectId;
    private String studentName,subjectName,status;
    private LocalDate date;
    public Attendance() {}
    public Attendance(int id,int studentId,int subjectId,String studentName,
                      String subjectName,LocalDate date,String status){
        this.id=id;this.studentId=studentId;this.subjectId=subjectId;
        this.studentName=studentName;this.subjectName=subjectName;
        this.date=date;this.status=status;
    }
    public int getId()             { return id; }
    public int getStudentId()      { return studentId; }
    public int getSubjectId()      { return subjectId; }
    public String getStudentName() { return studentName; }
    public String getSubjectName() { return subjectName; }
    public LocalDate getDate()     { return date; }
    public String getStatus()      { return status; }
    public void setId(int v)       { id=v; }
    public void setStudentId(int v){ studentId=v; }
    public void setSubjectId(int v){ subjectId=v; }
    public void setStudentName(String v){ studentName=v; }
    public void setSubjectName(String v){ subjectName=v; }
    public void setDate(LocalDate v){ date=v; }
    public void setStatus(String v){ status=v; }
}
