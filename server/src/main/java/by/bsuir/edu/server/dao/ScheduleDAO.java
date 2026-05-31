package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.Schedule;
import java.sql.*;
import java.util.*;

public class ScheduleDAO {
    private final Connection conn;
    public ScheduleDAO(Connection conn) { this.conn = conn; }

    public List<Schedule> findByGroup(String group) throws SQLException {
        String sql = "SELECT sc.id,sc.group_name,sc.subject_id,s.name AS subject_name," +
                     "u.login AS teacher_name,sc.day_of_week,sc.time_slot,sc.room " +
                     "FROM schedule sc JOIN subjects s ON s.id=sc.subject_id " +
                     "JOIN users u ON u.id=s.teacher_id " +
                     "WHERE sc.group_name=? ORDER BY sc.day_of_week,sc.time_slot";
        List<Schedule> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, group);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void insert(Schedule sc) throws SQLException {
        String sql = "INSERT INTO schedule(group_name,subject_id,day_of_week,time_slot,room) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sc.getGroup()); ps.setInt(2, sc.getSubjectId());
            ps.setString(3, sc.getDayOfWeek()); ps.setString(4, sc.getTimeSlot());
            ps.setString(5, sc.getRoom());
            ps.executeUpdate();
        }
    }

    private Schedule map(ResultSet rs) throws SQLException {
        return new Schedule(rs.getInt("id"), rs.getString("group_name"),
            rs.getInt("subject_id"), rs.getString("subject_name"),
            rs.getString("teacher_name"), rs.getString("day_of_week"),
            rs.getString("time_slot"), rs.getString("room"));
    }
}
