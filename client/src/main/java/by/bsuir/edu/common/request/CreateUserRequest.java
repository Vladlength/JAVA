package by.bsuir.edu.common.request;
import by.bsuir.edu.common.model.Role;
public class CreateUserRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String login, password; private Role role; private Integer studentId;
    public CreateUserRequest() {}
    public CreateUserRequest(String login,String password,Role role,Integer studentId){
        this.login=login;this.password=password;this.role=role;this.studentId=studentId;
    }
    public String getLogin()       { return login; }
    public String getPassword()    { return password; }
    public Role getRole()          { return role; }
    public Integer getStudentId()  { return studentId; }
}
