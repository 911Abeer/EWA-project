package com.placement.repository;

import com.placement.model.*;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@Repository
public class JdbcShortlistRepository implements ShortlistRepository {
    private final DataSource dataSource;
    public JdbcShortlistRepository(DataSource dataSource) { this.dataSource = dataSource; }

    @Override public void replaceCompanyResults(int companyId, List<ShortlistResult> results) throws Exception {
        try (Connection con=dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                try(PreparedStatement del=con.prepareStatement("DELETE FROM shortlists WHERE company_id=?")){del.setInt(1,companyId);del.executeUpdate();}
                String sql="INSERT INTO shortlists(student_id,company_id,eligible,matched_skills) VALUES(?,?,?,?)";
                try(PreparedStatement ps=con.prepareStatement(sql)){
                    for(ShortlistResult r:results){ps.setInt(1,r.getStudent().getId());ps.setInt(2,companyId);ps.setBoolean(3,r.isEligible());ps.setString(4,String.join(", ",r.getMatchedSkills()));ps.addBatch();}
                    ps.executeBatch();
                }
                con.commit();
            }catch(Exception e){con.rollback();throw e;}
        }
    }

    @Override public List<ShortlistResult> findByCompany(int companyId) throws Exception {
        String sql="SELECT s.id sid,s.name sname,s.cgpa,ss.skill,c.id cid,c.name cname,c.minimum_cgpa,cr.skill required_skill,sh.eligible,sh.matched_skills FROM shortlists sh JOIN students s ON sh.student_id=s.id JOIN companies c ON sh.company_id=c.id LEFT JOIN student_skills ss ON ss.student_id=s.id LEFT JOIN company_required_skills cr ON cr.company_id=c.id WHERE c.id=? ORDER BY s.cgpa DESC,s.name";
        return readResults(sql,companyId,true);
    }
    @Override public List<ShortlistResult> findEligibleCompaniesForStudent(int studentId) throws Exception {
        String sql="SELECT s.id sid,s.name sname,s.cgpa,ss.skill,c.id cid,c.name cname,c.minimum_cgpa,cr.skill required_skill,sh.eligible,sh.matched_skills FROM shortlists sh JOIN students s ON sh.student_id=s.id JOIN companies c ON sh.company_id=c.id LEFT JOIN student_skills ss ON ss.student_id=s.id LEFT JOIN company_required_skills cr ON cr.company_id=c.id WHERE s.id=? AND sh.eligible=TRUE ORDER BY c.name";
        return readResults(sql,studentId,false);
    }
    private List<ShortlistResult> readResults(String sql,int id,boolean includeRejected)throws Exception{
        Map<String,RowBuilder> map=new LinkedHashMap<>();
        try(Connection con=dataSource.getConnection();PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,id);try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    String key=rs.getInt("sid")+":"+rs.getInt("cid");
                    RowBuilder b=map.computeIfAbsent(key,k->new RowBuilder(rs));
                    String skill=rs.getString("skill");if(skill!=null)b.studentSkills.add(skill);
                    String required=rs.getString("required_skill");if(required!=null)b.requiredSkills.add(required);
                }
            }
        }
        List<ShortlistResult> out=new ArrayList<>();for(RowBuilder b:map.values())if(includeRejected||b.eligible)out.add(new ShortlistResult(new Student(b.sid,b.sname,b.cgpa,b.studentSkills),new Company(b.cid,b.cname,b.minimumCgpa,b.requiredSkills),b.eligible,b.matched));return out;
    }
    private static class RowBuilder{
        int sid,cid;String sname,cname;double cgpa,minimumCgpa;boolean eligible;Set<String> studentSkills=new TreeSet<>(),requiredSkills=new TreeSet<>(),matched=new TreeSet<>();
        RowBuilder(ResultSet r){try{sid=r.getInt("sid");cid=r.getInt("cid");sname=r.getString("sname");cname=r.getString("cname");cgpa=r.getDouble("cgpa");minimumCgpa=r.getDouble("minimum_cgpa");eligible=r.getBoolean("eligible");String m=r.getString("matched_skills");if(m!=null&&!m.isBlank())matched.addAll(Arrays.asList(m.split(",\\s*")));}catch(SQLException e){throw new RuntimeException(e);}}
    }
}
