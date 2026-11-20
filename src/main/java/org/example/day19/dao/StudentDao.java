package org.example.day19.dao;
import org.example.day19.dto.StudentStatisticsResponse;
import org.springframework.jdbc.core.JdbcTemplate;

import org.example.day19.dto.StudentCreateRequest;
import org.example.day19.entity.Student;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public class StudentDao {

    private final JdbcTemplate jdbcTemplate;

    public StudentDao(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    private final RowMapper<Student> studentRowMapper=
            (rs, rowNum) -> new Student(
                    rs.getString("snum"),
                    rs.getString("sname"),
                    rs.getString("sex"),
                    rs.getString("dept"),
                    rs.getString("birthday"),
                    rs.getString("telephone")
            );

    public List<Student> findAll() {

        String sql = "SELECT snum, sname, sex, dept, birthday, telephone "
                + "FROM dbo.Student "+"ORDER BY snum";

        return jdbcTemplate.query(sql,studentRowMapper);
    }
    public Student findById(String snum){
        String sql="SELECT snum,sname,sex,dept,birthday,telephone "
                +"FROM dbo.Student "
                +"WHERE snum=?";
        List<Student> students=jdbcTemplate.query(sql,studentRowMapper,snum);
        return students.isEmpty()?null:students.get(0);
    }
    public int add(StudentCreateRequest request){
        String sql="INSERT INTO dbo.Student(snum,sname,sex,dept,birthday,telephone) "
                +"VALUES(?,?,?,?,?,?)";
        try {
            return jdbcTemplate.update(
                    sql,
                    request.getSnum(),
                    request.getSname(),
                    request.getSex(),
                    request.getDept(),
                    request.getBirthday(),
                    request.getTelephone()
                    );
        }catch (org.springframework.dao.DuplicateKeyException e){
            return 0;
        }
    }
    public int deleteById(String snum){
        String sql="DELETE FROM dbo.Student WHERE snum=?";
        return jdbcTemplate.update(sql,snum);
    }
    public int updateDept(String snum,String dept){
        String sql="UPDATE dbo.Student "
                +"SET dept=? "
                +"WHERE snum=?";
        return jdbcTemplate.update(sql,dept,snum);
    }

    public List<Student> findByDept(String dept){
        String sql="SELECT snum,sname,sex,dept,birthday,telephone "
                +"FROM dbo.Student "
                +"WHERE dept=?";
        return jdbcTemplate.query(sql,studentRowMapper,dept);
    }

    public int updateTelephone(String snum,String telephone){
        String sql="UPDATE dbo.Student " +
                "SET telephone=? "+
                "WHERE snum=?";
        return jdbcTemplate.update(sql,telephone,snum);
    }

    public List<Student> findPage(int page,int size){
        int offset=(page-1)*size;
        String sql="SELECT snum,sname,sex,dept,birthday,telephone "
                +"FROM dbo.student "
                +"ORDER BY snum "
                +"OFFSET ? "
                +"FETCH NEXT ? ROWS ONLY";
        return jdbcTemplate.query(
                sql,
                studentRowMapper,
                offset,
                size
                );
    }

    public long countAll(){
        String sql="SELECT COUNT(*) "
                +"FROM dbo.student";
        Long count=jdbcTemplate.queryForObject(sql, Long.class);
        return count==null?0:count;
    }

    public List<StudentStatisticsResponse.DeptCount> countGroupByDept(){
        String sql="SELECT dept,COUNT(*)AS cnt "
                +"FROM dbo.student "
                +"GROUP BY dept";
        return jdbcTemplate.query(sql,(rs, rowNum) ->
                new StudentStatisticsResponse.DeptCount(
                        rs.getString("dept"),
                        rs.getLong("cnt")
                )
        );
    }
}
