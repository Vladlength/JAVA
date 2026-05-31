package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.Subject;
import java.sql.*;
import java.util.*;

public class SubjectDAO {
    private final Connection conn;
    public SubjectDAO(Connection conn) { this.conn = conn; }

    public List<Subject> findAll() throws SQLException {
        String sql = "SELECT s.id,s.name,s.teacher_id,u.login AS teacher_name " +
                     "FROM subjects s JOIN users u ON u.id=s.teacher_id ORDER BY s.name";
        List<Subject> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Subject> findByTeacher(int teacherId) throws SQLException {
        String sql = "SELECT s.id,s.name,s.teacher_id,u.login AS teacher_name " +
                     "FROM subjects s JOIN users u ON u.id=s.teacher_id WHERE s.teacher_id=? ORDER BY s.name";
        List<Subject> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(String name, int teacherId) throws SQLException {
        String sql = "INSERT INTO subjects(name,teacher_id) VALUES(?,?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name); ps.setInt(2, teacherId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private Subject map(ResultSet rs) throws SQLException {
        return new Subject(rs.getInt("id"), rs.getString("name"),
            rs.getInt("teacher_id"), rs.getString("teacher_name"));
    }
}
