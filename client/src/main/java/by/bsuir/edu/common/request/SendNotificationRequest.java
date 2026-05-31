package by.bsuir.edu.common.request;
public class SendNotificationRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int targetStudentId; // 0 = broadcast
    private String message;
    public SendNotificationRequest() {}
    public SendNotificationRequest(int targetStudentId, String message){
        this.targetStudentId=targetStudentId; this.message=message;
    }
    public int getTargetStudentId() { return targetStudentId; }
    public String getMessage()      { return message; }
}
