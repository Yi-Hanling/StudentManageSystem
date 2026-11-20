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

    // ========== 这里修改分页逻辑：页码转偏移量 ==========
    public StudentPageResponse findPage(int page,int size){
        int offset = (page - 1) * size;
        List<Student> students = studentMapper.findPage(offset, size);

        List<StudentResponse> records = students.stream()
                .map(StudentResponse::from)
                .toList();
        long total = studentMapper.countAll();

        return new StudentPageResponse(
                records,
                page,
                size,
                total
        );
    }

    public StudentStatisticsResponse getStatistics(){
        long total = studentMapper.countAll();
        List<StudentStatisticsResponse.DeptCount> deptCounts = studentMapper.countGroupByDept();
        return new StudentStatisticsResponse(total,deptCounts);
    }
}
