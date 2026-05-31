package by.bsuir.edu.common.request;
public class CreateScheduleRequest extends Request {
    private static final long serialVersionUID = 1L;
    private String group,dayOfWeek,timeSlot,room; private int subjectId;
    public CreateScheduleRequest() {}
    public CreateScheduleRequest(String group,int subjectId,String dayOfWeek,String timeSlot,String room){
        this.group=group;this.subjectId=subjectId;this.dayOfWeek=dayOfWeek;
        this.timeSlot=timeSlot;this.room=room;
    }
    public String getGroup()      { return group; }
    public int getSubjectId()     { return subjectId; }
    public String getDayOfWeek()  { return dayOfWeek; }
    public String getTimeSlot()   { return timeSlot; }
    public String getRoom()       { return room; }
}
