package by.bsuir.edu.common.model;
import java.io.Serializable;
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id; private String firstName, lastName, patronymic, group;
    private boolean active;
    public Student() {}
    public Student(int id,String fn,String ln,String pat,String gr,boolean active){
        this.id=id;this.firstName=fn;this.lastName=ln;this.patronymic=pat;this.group=gr;this.active=active;
    }
    public int getId()            { return id; }
    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public String getPatronymic() { return patronymic; }
    public String getGroup()      { return group; }
    public boolean isActive()     { return active; }
    public void setId(int id)     { this.id=id; }
    public void setFirstName(String v)  { firstName=v; }
    public void setLastName(String v)   { lastName=v; }
    public void setPatronymic(String v) { patronymic=v; }
    public void setGroup(String v)      { group=v; }
    public void setActive(boolean v)    { active=v; }
    public String getFullName() { return lastName+" "+firstName+(patronymic!=null?" "+patronymic:""); }
    @Override public String toString() { return getFullName()+" ("+group+")"; }
}
