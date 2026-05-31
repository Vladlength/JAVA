package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.dto.AuthData;
import by.bsuir.edu.common.request.LoginRequest;
import by.bsuir.edu.common.response.*;
import by.bsuir.edu.server.service.AuthService;

public class LoginHandler implements RequestHandler<LoginRequest> {
    private final AuthService authService = new AuthService();
    @Override
    public Response handle(LoginRequest req) throws Exception {
        AuthData data = authService.authenticate(req.getLogin(), req.getPassword());
        return new DataResponse<>("Authenticated", data);
    }
}
