package by.bsuir.edu.common.model;
import java.io.Serializable;
import java.time.LocalDateTime;
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id,targetStudentId;
    private String fromTeacher,message;
    private LocalDateTime createdAt;
    private boolean read;
    public Notification() {}
    public Notification(int id,int targetStudentId,String fromTeacher,
                        String message,LocalDateTime createdAt,boolean read){
        this.id=id;this.targetStudentId=targetStudentId;
        this.fromTeacher=fromTeacher;this.message=message;
        this.createdAt=createdAt;this.read=read;
    }
    public int getId()                { return id; }
    public int getTargetStudentId()   { return targetStudentId; }
    public String getFromTeacher()    { return fromTeacher; }
    public String getMessage()        { return message; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public boolean isRead()           { return read; }
    public void setId(int v)          { id=v; }
    public void setTargetStudentId(int v){ targetStudentId=v; }
    public void setFromTeacher(String v){ fromTeacher=v; }
    public void setMessage(String v)  { message=v; }
    public void setCreatedAt(LocalDateTime v){ createdAt=v; }
    public void setRead(boolean v)    { read=v; }
}
