package dao;

import util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public final class EnrollmentDAO {
    public void insertBatch(Connection connection, long studentId, long[] classIds) throws SQLException {
        try (var statement = connection.prepareStatement(
                "INSERT INTO enrollments(student_id, class_id) VALUES (?, ?)")) {
            for (long classId : classIds) {
                statement.setLong(1, studentId);
                statement.setLong(2, classId);
                statement.executeUpdate();
            }
        }
    }

    public boolean withdraw(long studentId, long classId) throws SQLException {
        try (var connection = DBUtil.connect();
             var statement = connection.prepareStatement("DELETE FROM enrollments WHERE student_id=? AND class_id=?")) {
            statement.setLong(1, studentId);
            statement.setLong(2, classId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean recordGrade(long studentId, long classId, BigDecimal grade) throws SQLException {
        try (var connection = DBUtil.connect();
             var statement = connection.prepareStatement("UPDATE enrollments SET grade=? WHERE student_id=? AND class_id=?")) {
            statement.setBigDecimal(1, grade);
            statement.setLong(2, studentId);
            statement.setLong(3, classId);
            return statement.executeUpdate() == 1;
        }
    }
}
