package by.bsuir.edu.common.model;
import java.io.Serializable;
public class Schedule implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id,subjectId;
    private String group,subjectName,teacherName,dayOfWeek,timeSlot,room;
    public Schedule() {}
    public Schedule(int id,String group,int subjectId,String subjectName,
                    String teacherName,String dayOfWeek,String timeSlot,String room){
        this.id=id;this.group=group;this.subjectId=subjectId;
        this.subjectName=subjectName;this.teacherName=teacherName;
        this.dayOfWeek=dayOfWeek;this.timeSlot=timeSlot;this.room=room;
    }
    public int getId()             { return id; }
    public String getGroup()       { return group; }
    public int getSubjectId()      { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public String getTeacherName() { return teacherName; }
    public String getDayOfWeek()   { return dayOfWeek; }
    public String getTimeSlot()    { return timeSlot; }
    public String getRoom()        { return room; }
    public void setId(int v)       { id=v; }
    public void setGroup(String v) { group=v; }
    public void setSubjectId(int v){ subjectId=v; }
    public void setSubjectName(String v){ subjectName=v; }
    public void setTeacherName(String v){ teacherName=v; }
    public void setDayOfWeek(String v)  { dayOfWeek=v; }
    public void setTimeSlot(String v)   { timeSlot=v; }
    public void setRoom(String v)       { room=v; }
}
