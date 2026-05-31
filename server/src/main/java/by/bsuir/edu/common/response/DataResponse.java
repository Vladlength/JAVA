package by.bsuir.edu.common.response;
import java.io.Serializable;
public class DataResponse<T extends Serializable> extends Response {
    private static final long serialVersionUID = 1L;
    private final T data;
    public DataResponse(String message, T data) { super(true, message); this.data = data; }
    public T getData() { return data; }
}
