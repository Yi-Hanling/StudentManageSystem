package org.example.day19.mapper;

import org.example.day19.dto.StudentCreateRequest;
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

    List<Student> findPage(int page, int size);

    long countAll();

    List<StudentStatisticsResponse.DeptCount> countGroupByDept();

}
