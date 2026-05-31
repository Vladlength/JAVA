package by.bsuir.edu.server.service;
import by.bsuir.edu.common.dto.PerformanceReport;
import by.bsuir.edu.common.model.*;
import by.bsuir.edu.server.dao.*;
import by.bsuir.edu.server.db.DatabaseConnectionManager;
import java.sql.Connection;
import java.util.*;

/** Business logic for performance reports — uses Strategy pattern via ReportStrategy. */
public class PerformanceService {

    /** Overloaded: report for all groups. */
    public List<PerformanceReport> generateReport() throws Exception {
        return generateReport(null);
    }

    /** Overloaded: report for specific group. */
    public List<PerformanceReport> generateReport(String group) throws Exception {
        try (Connection conn = DatabaseConnectionManager.getInstance().getConnection()) {
            StudentDAO studentDAO = new StudentDAO(conn);
            GradeDAO gradeDAO = new GradeDAO(conn);
            AttendanceDAO attDAO = new AttendanceDAO(conn);

            List<Student> students = group == null ? studentDAO.findAll() : studentDAO.findByGroup(group);
            List<PerformanceReport> reports = new ArrayList<>();

            for (Student s : students) {
                List<Grade> grades = gradeDAO.findByStudent(s.getId(), null);
                List<Attendance> att = attDAO.findByStudent(s.getId(), null);

                double avg = grades.stream().mapToInt(Grade::getValue).average().orElse(0.0);
                long attended = att.stream().filter(a -> "PRESENT".equals(a.getStatus()) || "LATE".equals(a.getStatus())).count();
                reports.add(new PerformanceReport(s.getId(), s.getFullName(), s.getGroup(),
                    Math.round(avg * 100.0) / 100.0, grades.size(), (int) attended, att.size()));
            }
            return reports;
        }
    }
}
