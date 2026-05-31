package by.bsuir.edu.common.request;
public class GetGradesRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int studentId; private Integer subjectId; // null = all subjects
    public GetGradesRequest() {}
    public GetGradesRequest(int studentId, Integer subjectId){
        this.studentId=studentId; this.subjectId=subjectId;
    }
    public int getStudentId()      { return studentId; }
    public Integer getSubjectId()  { return subjectId; }
}
