package by.bsuir.edu.server.handler;
import by.bsuir.edu.common.request.Request;
import by.bsuir.edu.common.response.Response;
/** Generic handler interface — Strategy pattern. */
public interface RequestHandler<T extends Request> {
    Response handle(T request) throws Exception;
}
