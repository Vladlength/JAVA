package by.bsuir.edu.common.dto;
import java.io.Serializable;
public class PerformanceReport implements Serializable {
    private static final long serialVersionUID = 1L;
    private int studentId; private String studentName, group;
    private double averageGrade; private int totalGrades;
    private int attendedLessons; private int totalLessons;
    public PerformanceReport() {}
    public PerformanceReport(int studentId,String studentName,String group,
            double averageGrade,int totalGrades,int attendedLessons,int totalLessons){
        this.studentId=studentId;this.studentName=studentName;this.group=group;
        this.averageGrade=averageGrade;this.totalGrades=totalGrades;
        this.attendedLessons=attendedLessons;this.totalLessons=totalLessons;
    }
    public int getStudentId()          { return studentId; }
    public String getStudentName()     { return studentName; }
    public String getGroup()           { return group; }
    public double getAverageGrade()    { return averageGrade; }
    public int getTotalGrades()        { return totalGrades; }
    public int getAttendedLessons()    { return attendedLessons; }
    public int getTotalLessons()       { return totalLessons; }
    public double getAttendancePercent(){
        return totalLessons==0?0.0:100.0*attendedLessons/totalLessons;
    }
}
