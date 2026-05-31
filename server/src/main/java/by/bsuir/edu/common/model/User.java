package by.bsuir.edu.common.model;
import java.io.Serializable;
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id; private String login; private String passwordHash;
    private Role role; private Integer studentId;
    public User() {}
    public User(int id, String login, String passwordHash, Role role, Integer studentId) {
        this.id=id; this.login=login; this.passwordHash=passwordHash;
        this.role=role; this.studentId=studentId;
    }
    public int getId()               { return id; }
    public String getLogin()         { return login; }
    public String getPasswordHash()  { return passwordHash; }
    public Role getRole()            { return role; }
    public Integer getStudentId()    { return studentId; }
    public void setId(int id)        { this.id=id; }
    public void setLogin(String l)   { this.login=l; }
    public void setPasswordHash(String h) { this.passwordHash=h; }
    public void setRole(Role r)      { this.role=r; }
    public void setStudentId(Integer s){ this.studentId=s; }
    @Override public String toString() { return login+" ["+role+"]"; }
}
