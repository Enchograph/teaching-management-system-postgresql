package service;

import dao.EnrollmentDAO;
import util.DBUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;

public final class EnrollmentService {
    private final EnrollmentDAO enrollments = new EnrollmentDAO();

    public void enroll(long studentId, long... classIds) throws SQLException {
        if (classIds.length == 0) {
            throw new IllegalArgumentException("至少指定一个教学班");
        }
        long[] orderedClassIds = classIds.clone();
        Arrays.sort(orderedClassIds);
        try (var connection = DBUtil.connect()) {
            connection.setAutoCommit(false);
            try {
                enrollments.insertBatch(connection, studentId, orderedClassIds);
                connection.commit();
            } catch (SQLException error) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    error.addSuppressed(rollbackError);
                }
                throw error;
            }
        }
    }

    public boolean withdraw(long studentId, long classId) throws SQLException {
        return enrollments.withdraw(studentId, classId);
    }

    public boolean recordGrade(long studentId, long classId, BigDecimal grade) throws SQLException {
        return enrollments.recordGrade(studentId, classId, grade);
    }
}
