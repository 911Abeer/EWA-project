package com.placement.repository;

import com.placement.model.Student;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@Repository
public class JdbcStudentRepository implements StudentRepository {
    private final DataSource dataSource;
    public JdbcStudentRepository(DataSource dataSource) { this.dataSource = dataSource; }

    @Override public void save(Student student) throws Exception {
        String studentSql = "INSERT INTO students(id,name,cgpa) VALUES(?,?,?) ON DUPLICATE KEY UPDATE name=VALUES(name),cgpa=VALUES(cgpa)";
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(studentSql)) {
                    ps.setInt(1, student.getId()); ps.setString(2, student.getName()); ps.setDouble(3, student.getCgpa()); ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM student_skills WHERE student_id=?")) { ps.setInt(1, student.getId()); ps.executeUpdate(); }
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO student_skills(student_id,skill) VALUES(?,?)")) {
                    for (String skill : student.getSkills()) { ps.setInt(1, student.getId()); ps.setString(2, skill); ps.addBatch(); }
                    ps.executeBatch();
                }
                con.commit();
            } catch (Exception e) { con.rollback(); throw e; }
        }
    }

    @Override public List<Student> findAll() throws Exception {
        Map<Integer, StudentBuilder> map = new LinkedHashMap<>();
        String sql = "SELECT s.id,s.name,s.cgpa,ss.skill FROM students s LEFT JOIN student_skills ss ON s.id=ss.student_id ORDER BY s.id";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                StudentBuilder b = map.computeIfAbsent(id, k -> new StudentBuilder(id, safeString(rs, "name"), safeDouble(rs, "cgpa")));
                String skill = rs.getString("skill"); if (skill != null) b.skills.add(skill);
            }
        }
        List<Student> list = new ArrayList<>();
        for (StudentBuilder b : map.values()) list.add(new Student(b.id, b.name, b.cgpa, b.skills));
        return list;
    }
    private static String safeString(ResultSet rs, String col) { try { return rs.getString(col); } catch (SQLException e) { throw new RuntimeException(e); } }
    private static double safeDouble(ResultSet rs, String col) { try { return rs.getDouble(col); } catch (SQLException e) { throw new RuntimeException(e); } }
    private static class StudentBuilder { int id; String name; double cgpa; Set<String> skills=new TreeSet<>(String.CASE_INSENSITIVE_ORDER); StudentBuilder(int i,String n,double c){id=i;name=n;cgpa=c;} }
}
