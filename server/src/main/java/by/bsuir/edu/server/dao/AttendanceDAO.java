package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.Attendance;
import java.sql.*;
import java.util.*;

public class AttendanceDAO {
    private final Connection conn;
    public AttendanceDAO(Connection conn) { this.conn = conn; }

    public List<Attendance> findByStudent(int studentId, Integer subjectId) throws SQLException {
        String sql = "SELECT a.id,a.student_id,a.subject_id,s.name AS subject_name," +
            "(st.last_name||' '||st.first_name) AS student_name,a.date,a.status " +
            "FROM attendance a JOIN subjects s ON s.id=a.subject_id " +
            "JOIN students st ON st.id=a.student_id " +
            "WHERE a.student_id=?" + (subjectId != null ? " AND a.subject_id=?" : "") +
            " ORDER BY a.date DESC";
        List<Attendance> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            if (subjectId != null) ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void insertOrUpdate(Attendance a) throws SQLException {
        String sql = "INSERT INTO attendance(student_id,subject_id,date,status) VALUES(?,?,?,?) " +
                     "ON CONFLICT(student_id,subject_id,date) DO UPDATE SET status=EXCLUDED.status";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getStudentId()); ps.setInt(2, a.getSubjectId());
            ps.setDate(3, java.sql.Date.valueOf(a.getDate())); ps.setString(4, a.getStatus());
            ps.executeUpdate();
        }
    }

    private Attendance map(ResultSet rs) throws SQLException {
        return new Attendance(rs.getInt("id"), rs.getInt("student_id"), rs.getInt("subject_id"),
            rs.getString("student_name"), rs.getString("subject_name"),
            rs.getDate("date").toLocalDate(), rs.getString("status"));
    }
}
