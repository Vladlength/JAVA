package by.bsuir.edu.server.dao;
import by.bsuir.edu.common.model.*;
import java.sql.*;
import java.util.*;

public class UserDAO {
    private final Connection conn;
    public UserDAO(Connection conn) { this.conn = conn; }

    public User findByLogin(String login) throws SQLException {
        String sql = "SELECT id,login,password_hash,role,student_id FROM users WHERE login=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapUser(rs);
            }
        }
    }

    public List<User> findByRole(Role role) throws SQLException {
        String sql = "SELECT id,login,password_hash,role,student_id FROM users WHERE role=?";
        List<User> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapUser(rs));
            }
        }
        return list;
    }

    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO users(login,password_hash,role,student_id) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRole().name());
            if (u.getStudentId() != null) ps.setInt(4, u.getStudentId());
            else ps.setNull(4, Types.INTEGER);
            ps.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        int stuId = rs.getInt("student_id");
        return new User(rs.getInt("id"), rs.getString("login"),
            rs.getString("password_hash"),
            Role.valueOf(rs.getString("role")),
            rs.wasNull() ? null : stuId);
    }
}
