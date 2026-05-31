package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.Grade;
import java.sql.*;
import java.util.*;

public class GradeDAO {
    private final Connection conn;
    public GradeDAO(Connection conn) { this.conn = conn; }

    public List<Grade> findByStudent(int studentId, Integer subjectId) throws SQLException {
        String sql = "SELECT g.id,g.student_id,g.subject_id,s.name AS subject_name," +
            "(st.last_name||' '||st.first_name) AS student_name," +
            "g.value,g.grade_type,g.date,g.comment " +
            "FROM grades g JOIN subjects s ON s.id=g.subject_id " +
            "JOIN students st ON st.id=g.student_id " +
            "WHERE g.student_id=?" + (subjectId != null ? " AND g.subject_id=?" : "") +
            " ORDER BY g.date DESC";
        List<Grade> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            if (subjectId != null) ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Grade> findBySubject(int subjectId) throws SQLException {
        String sql = "SELECT g.id,g.student_id,g.subject_id,s.name AS subject_name," +
            "(st.last_name||' '||st.first_name) AS student_name," +
            "g.value,g.grade_type,g.date,g.comment " +
            "FROM grades g JOIN subjects s ON s.id=g.subject_id " +
            "JOIN students st ON st.id=g.student_id " +
            "WHERE g.subject_id=? ORDER BY st.last_name, g.date DESC";
        List<Grade> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void insert(Grade g) throws SQLException {
        String sql = "INSERT INTO grades(student_id,subject_id,value,grade_type,date,comment) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, g.getStudentId()); ps.setInt(2, g.getSubjectId());
            ps.setInt(3, g.getValue()); ps.setString(4, g.getGradeType());
            ps.setDate(5, java.sql.Date.valueOf(g.getDate()));
            ps.setString(6, g.getComment());
            ps.executeUpdate();
        }
    }

    private Grade map(ResultSet rs) throws SQLException {
        return new Grade(rs.getInt("id"), rs.getInt("student_id"), rs.getInt("subject_id"),
            rs.getString("subject_name"), rs.getString("student_name"),
            rs.getInt("value"), rs.getString("grade_type"),
            rs.getDate("date").toLocalDate(), rs.getString("comment"));
    }
}
