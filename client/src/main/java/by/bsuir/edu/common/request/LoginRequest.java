package by.bsuir.edu.common.request;
public class LoginRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String login; private String password;
    public LoginRequest() {}
    public LoginRequest(String login, String password){ this.login=login; this.password=password; }
    public String getLogin()    { return login; }
    public String getPassword() { return password; }
}
