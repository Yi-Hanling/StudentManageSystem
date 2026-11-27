package org.example.day19.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.day19.dto.StudentCreateRequest;
import org.example.day19.dto.StudentResponse;
import org.example.day19.dto.StudentStatisticsResponse;
import org.example.day19.entity.Student;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StudentMapper {

    Student findById(String snum);

    List<Student> findAll();

    int add(StudentCreateRequest request);

    int deleteById(String snum);

    int updateDept(String snum, String dept);

    int updateTelephone(String telephone, String snum);

    List<Student> findByDept(String dept);

    List<StudentStatisticsResponse.DeptCount> countGroupByDept();

    List<Student> searchStudents(String name, String dept);

    List<Student> findByIds(@Param("ids") List<Integer> ids);

    List<Student> findPage(
            @Param("offset") int offset,
            @Param("size") int size
    );

    long countStudents();

    long count();
}
