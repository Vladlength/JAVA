package by.bsuir.edu.common.request;
public class CreateSubjectRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String name; private int teacherId;
    public CreateSubjectRequest() {}
    public CreateSubjectRequest(String name, int teacherId){ this.name=name; this.teacherId=teacherId; }
    public String getName()    { return name; }
    public int getTeacherId()  { return teacherId; }
}
