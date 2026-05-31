package by.bsuir.edu.common.model;
import java.io.Serializable;
public class Subject implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id; private String name; private int teacherId; private String teacherName;
    public Subject() {}
    public Subject(int id,String name,int teacherId,String teacherName){
        this.id=id;this.name=name;this.teacherId=teacherId;this.teacherName=teacherName;
    }
    public int getId()             { return id; }
    public String getName()        { return name; }
    public int getTeacherId()      { return teacherId; }
    public String getTeacherName() { return teacherName; }
    public void setId(int id)      { this.id=id; }
    public void setName(String n)  { name=n; }
    public void setTeacherId(int t){ teacherId=t; }
    public void setTeacherName(String n){ teacherName=n; }
    @Override public String toString(){ return name; }
}
