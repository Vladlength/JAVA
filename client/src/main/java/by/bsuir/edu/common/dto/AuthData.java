package by.bsuir.edu.common.dto;
import by.bsuir.edu.common.model.Role;
import java.io.Serializable;
public class AuthData implements Serializable {
    private static final long serialVersionUID = 1L;
    private int userId; private String login; private Role role; private Integer studentId;
    public AuthData() {}
    public AuthData(int userId,String login,Role role,Integer studentId){
        this.userId=userId;this.login=login;this.role=role;this.studentId=studentId;
    }
    public int getUserId()         { return userId; }
    public String getLogin()       { return login; }
    public Role getRole()          { return role; }
    public Integer getStudentId()  { return studentId; }
}
