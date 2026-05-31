package by.bsuir.edu.common.response;
public class ErrorResponse extends Response {
    private static final long serialVersionUID = 1L;
    public ErrorResponse(String message) { super(false, message); }
}
