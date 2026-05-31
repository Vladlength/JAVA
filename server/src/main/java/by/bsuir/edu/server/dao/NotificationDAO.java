package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.Notification;
import java.sql.*;
import java.util.*;

public class NotificationDAO {
    private final Connection conn;
    public NotificationDAO(Connection conn) { this.conn = conn; }

    public List<Notification> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT id,target_student_id,from_teacher,message,created_at,is_read " +
                     "FROM notifications WHERE target_student_id=? OR target_student_id=0 ORDER BY created_at DESC";
        List<Notification> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void insert(Notification n) throws SQLException {
        String sql = "INSERT INTO notifications(target_student_id,from_teacher,message) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, n.getTargetStudentId());
            ps.setString(2, n.getFromTeacher());
            ps.setString(3, n.getMessage());
            ps.executeUpdate();
        }
    }

    private Notification map(ResultSet rs) throws SQLException {
        return new Notification(rs.getInt("id"), rs.getInt("target_student_id"),
            rs.getString("from_teacher"), rs.getString("message"),
            rs.getTimestamp("created_at").toLocalDateTime(), rs.getBoolean("is_read"));
    }
}
