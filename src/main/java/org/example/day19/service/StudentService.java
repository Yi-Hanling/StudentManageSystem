package org.example.day19.service;

import org.example.day19.dto.StudentCreateRequest;
import org.example.day19.dto.StudentPageResponse;
import org.example.day19.dto.StudentResponse;
import org.example.day19.dto.StudentStatisticsResponse;
import org.example.day19.entity.Student;
import org.example.day19.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentMapper studentMapper;
    private final OperationLogService logService;

    public StudentService(StudentMapper studentMapper,
                          OperationLogService logService) {
        this.studentMapper = studentMapper;
        this.logService = logService;
    }

    @Transactional(rollbackFor = Exception.class)
    public void testRequired(){
        logService.saveLogRequired("REQUIRED测试");
        throw new RuntimeException("模拟业务失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public void testRequiresNew(){
        logService.saveLogRequiresNew("REQUIRES_NEW测试");
        throw new RuntimeException("模拟业务失败");
    }

    public List<Student> findAll(){
        return studentMapper.findAll();
    }

    public Student findById(String snum){
        return studentMapper.findById(snum);
    }

    public int add(StudentCreateRequest request){
        int result = studentMapper.add(request);
        if (result>0){
            return 1;
        }
        else if (result==0){
            return 0;
        }
        return -1;
    }

    public int deleteById(String snum){
        return studentMapper.deleteById(snum);
    }

    public int updateDept(String snum,String dept){
        Student student = studentMapper.findById(snum);
        if (student==null){
            return 0;
        }
        int result = studentMapper.updateDept(snum,dept);
        return result>0?1:0;
    }

    public List<StudentResponse> findByDept(String dept){
        List<Student> students = studentMapper.findByDept(dept);
        return students.stream().map(StudentResponse::from).toList();
    }

    public List<StudentResponse> searchStudents(String name,String dept){
        List<Student> studentList = studentMapper.searchStudents(name, dept);
        return studentList.stream().map(StudentResponse::from).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStudentInfo(
            String snum,
            String dept,
            String telephone
    ){
        int deptRows = studentMapper.updateDept(snum,dept);
        if (deptRows!=1){
            throw new IllegalStateException("修改院系失败");
        }
        int telephoneRows = studentMapper.updateTelephone(telephone,snum);
        if (telephoneRows!=1){
            throw new IllegalStateException("修改电话失败");
        }
    }

    public StudentStatisticsResponse getStatistics(){
        long total = studentMapper.countStudents();
        List<StudentStatisticsResponse.DeptCount> deptCounts = studentMapper.countGroupByDept();
        return new StudentStatisticsResponse(total,deptCounts);
    }

    //新增foreach逐项查询功能
    public List<StudentResponse> findByIds(List<Integer> ids){
        if (ids==null||ids.isEmpty()){
            return List.of();
        }
        List<Student> studentList=studentMapper.findByIds(ids);
        return studentList.stream().map(StudentResponse::from).toList();
    }

    //分页查询
    public StudentPageResponse findPage(int page, int size) {
        int offset = (page - 1) * size;
        List<Student> studentList = studentMapper.findPage(offset, size);
        // 实体转DTO
        List<StudentResponse> responseList = studentList.stream()
                .map(StudentResponse::from)
                .toList();
        // 查询总条数
        long total = studentMapper.count();

        // 直接调用带参构造，自动算出 totalPages
        return new StudentPageResponse(responseList, page, size, total);
    }


}
