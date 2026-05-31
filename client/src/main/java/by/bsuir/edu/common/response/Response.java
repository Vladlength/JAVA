package by.bsuir.edu.common.response;
import java.io.Serializable;
/** Abstract base response — all concrete responses extend this. */
public abstract class Response implements Serializable {
    private static final long serialVersionUID = 1L;
    private final boolean success;
    private final String message;
    protected Response(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
