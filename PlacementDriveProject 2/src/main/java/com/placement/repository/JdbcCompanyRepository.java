package com.placement.repository;

import com.placement.model.Company;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@Repository
public class JdbcCompanyRepository implements CompanyRepository {
    private final DataSource dataSource;
    public JdbcCompanyRepository(DataSource dataSource) { this.dataSource = dataSource; }

    @Override public void save(Company company) throws Exception {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO companies(id,name,minimum_cgpa) VALUES(?,?,?) ON DUPLICATE KEY UPDATE name=VALUES(name),minimum_cgpa=VALUES(minimum_cgpa)")) {
                    ps.setInt(1, company.getId()); ps.setString(2, company.getName()); ps.setDouble(3, company.getMinimumCgpa()); ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM company_required_skills WHERE company_id=?")) { ps.setInt(1, company.getId()); ps.executeUpdate(); }
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO company_required_skills(company_id,skill) VALUES(?,?)")) {
                    for (String skill : company.getRequiredSkills()) { ps.setInt(1, company.getId()); ps.setString(2, skill); ps.addBatch(); }
                    ps.executeBatch();
                }
                con.commit();
            } catch (Exception e) { con.rollback(); throw e; }
        }
    }

    @Override public List<Company> findAll() throws Exception {
        Map<Integer, CompanyBuilder> map = new LinkedHashMap<>();
        String sql = "SELECT c.id,c.name,c.minimum_cgpa,cr.skill FROM companies c LEFT JOIN company_required_skills cr ON c.id=cr.company_id ORDER BY c.id";
        try (Connection con=dataSource.getConnection(); PreparedStatement ps=con.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                int id=rs.getInt("id");
                CompanyBuilder b=map.computeIfAbsent(id,k -> new CompanyBuilder(id, getString(rs,"name"),getDouble(rs,"minimum_cgpa")));
                String skill=rs.getString("skill"); if(skill!=null)b.skills.add(skill);
            }
        }
        List<Company> list=new ArrayList<>(); for(CompanyBuilder b:map.values())list.add(new Company(b.id,b.name,b.cgpa,b.skills)); return list;
    }
    private static String getString(ResultSet r,String c){try{return r.getString(c);}catch(SQLException e){throw new RuntimeException(e);}}
    private static double getDouble(ResultSet r,String c){try{return r.getDouble(c);}catch(SQLException e){throw new RuntimeException(e);}}
    private static class CompanyBuilder {int id;String name;double cgpa;Set<String> skills=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);CompanyBuilder(int i,String n,double c){id=i;name=n;cgpa=c;}}
}
