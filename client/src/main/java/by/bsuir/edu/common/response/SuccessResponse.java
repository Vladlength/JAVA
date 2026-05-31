package by.bsuir.edu.common.response;
public class SuccessResponse extends Response {
    private static final long serialVersionUID = 1L;
    public SuccessResponse(String message) { super(true, message); }
}
