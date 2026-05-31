package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.Student;
import java.sql.*;
import java.util.*;

public class StudentDAO {
    private final Connection conn;
    public StudentDAO(Connection conn) { this.conn = conn; }

    public List<Student> findAll() throws SQLException {
        return findByGroup(null);
    }

    public List<Student> findByGroup(String group) throws SQLException {
        String sql = group == null
            ? "SELECT id,first_name,last_name,patronymic,group_name,active FROM students ORDER BY last_name"
            : "SELECT id,first_name,last_name,patronymic,group_name,active FROM students WHERE group_name=? ORDER BY last_name";
        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (group != null) ps.setString(1, group);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT id,first_name,last_name,patronymic,group_name,active FROM students WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Student s) throws SQLException {
        String sql = "INSERT INTO students(first_name,last_name,patronymic,group_name,active) VALUES(?,?,?,?,?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName()); ps.setString(2, s.getLastName());
            ps.setString(3, s.getPatronymic()); ps.setString(4, s.getGroup());
            ps.setBoolean(5, s.isActive());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public void update(Student s) throws SQLException {
        String sql = "UPDATE students SET first_name=?,last_name=?,patronymic=?,group_name=?,active=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName()); ps.setString(2, s.getLastName());
            ps.setString(3, s.getPatronymic()); ps.setString(4, s.getGroup());
            ps.setBoolean(5, s.isActive()); ps.setInt(6, s.getId());
            ps.executeUpdate();
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("first_name"),
            rs.getString("last_name"), rs.getString("patronymic"),
            rs.getString("group_name"), rs.getBoolean("active"));
    }
}
