package by.bsuir.edu.common.request;
public class CreateStudentRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String firstName, lastName, patronymic, group;
    public CreateStudentRequest() {}
    public CreateStudentRequest(String fn,String ln,String pat,String gr){
        this.firstName=fn;this.lastName=ln;this.patronymic=pat;this.group=gr;
    }
    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public String getPatronymic() { return patronymic; }
    public String getGroup()      { return group; }
}
