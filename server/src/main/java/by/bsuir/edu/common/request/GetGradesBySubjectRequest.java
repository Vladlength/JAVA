package by.bsuir.edu.common.request;
public class GetGradesBySubjectRequest extends Request {
    private static final long serialVersionUID = 1L;
    private int subjectId;
    public GetGradesBySubjectRequest() {}
    public GetGradesBySubjectRequest(int subjectId){ this.subjectId=subjectId; }
    public int getSubjectId(){ return subjectId; }
}
