package by.bsuir.edu.common.request;
public class UpdateStudentRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int studentId; private String firstName,lastName,patronymic,group; private boolean active;
    public UpdateStudentRequest() {}
    public UpdateStudentRequest(int id,String fn,String ln,String pat,String gr,boolean active){
        this.studentId=id;this.firstName=fn;this.lastName=ln;
        this.patronymic=pat;this.group=gr;this.active=active;
    }
    public int getStudentId()     { return studentId; }
    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public String getPatronymic() { return patronymic; }
    public String getGroup()      { return group; }
    public boolean isActive()     { return active; }
}
