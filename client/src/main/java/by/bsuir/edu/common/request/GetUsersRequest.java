package by.bsuir.edu.common.request;
import by.bsuir.edu.common.model.Role;
public class GetUsersRequest extends Request {
    private static final long serialVersionUID = 1L;
    private Role roleFilter;
    public GetUsersRequest() {}
    public GetUsersRequest(Role roleFilter){ this.roleFilter=roleFilter; }
    public Role getRoleFilter(){ return roleFilter; }
}
