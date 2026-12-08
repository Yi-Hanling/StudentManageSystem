package org.example.day19.service;

import org.example.day19.common.StudentNotFoundException;
import org.example.day19.dto.StudentCreateRequest;
import org.example.day19.dto.StudentPageResponse;
import org.example.day19.dto.StudentResponse;
import org.example.day19.dto.StudentStatisticsResponse;
import org.example.day19.entity.Student;
import org.example.day19.mapper.StudentMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.example.day19.redis.RedisKeyConstant;

import javax.management.relation.RelationNotFoundException;


@Service
public class StudentService {
    private static final Logger log=LoggerFactory.getLogger(StudentService.class);
    private final StudentMapper studentMapper;
    private final OperationLogService logService;

    public StudentService(StudentMapper studentMapper,
                          OperationLogService logService) {
        this.studentMapper = studentMapper;
        this.logService = logService;
    }

    @Transactional(rollbackFor = Exception.class)
    public void testRequired(){
        log.info("测试REQUIRED传播行为开始");
        logService.saveLogRequired("REQUIRED测试");
        throw new RuntimeException("模拟业务失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public void testRequiresNew(){
        log.info("测试REQUIRES_NEW传播行为开始");
        logService.saveLogRequiresNew("REQUIRES_NEW测试");
        throw new RuntimeException("模拟业务失败");
    }
    @Cacheable(
            cacheNames = RedisKeyConstant.STUDENT_LIST,
            key = "'all'"
    )
    public List<Student> findAll(){
        log.debug("查询所有学生列表");
        return studentMapper.findAll();
    }

    @Cacheable(
            cacheNames = RedisKeyConstant.STUDENT_INFO,
            key = "#snum"
    )
    public Student findById(String snum){
        log.debug("查询学生详情，snum={}",snum);
        Student student=studentMapper.findById(snum);
        if (student==null){
            log.warn("查询学生失败，学生不存在，snum={}",snum);
            throw new StudentNotFoundException(snum);
        }
        return student;
    }
    @Caching(evict = {
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_LIST,
                    allEntries = true
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_STAT,
                    allEntries = true
            )
    })
    @Transactional
    public int add(StudentCreateRequest request){
        log.info("新增学生，snum={},name={}",request.getSnum(),request.getSname());
        int result = studentMapper.add(request);
        if (result>0){
            log.info("新增学生成功，snum={}",request.getSnum());
            return 1;
        }
        else if (result==0){
            log.warn("新增学生失败，学号已存在，snum={}",request.getSnum());
            return 0;
        }
        log.error("新增学生失败，数据库异常，snum={}",request.getSnum());
        return -1;
    }
    @Caching(evict = {
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_INFO,
                    key = "#snum"
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_LIST,
                    allEntries = true
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_STAT,
                    allEntries = true
            )
    })
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(String snum){
        log.info("删除学生,snum={}",snum);
        int res=studentMapper.deleteById(snum);
        if (res==0){
            log.warn("删除失败，学生不存在，snum={}",snum);
            throw new StudentNotFoundException(snum);
        }
        log.info("删除学生成功,snum={}",snum);
    }
    @Caching(evict = {
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_INFO,
                    key = "#snum"
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_LIST,
                    allEntries = true
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_STAT,
                    allEntries = true
            )
    })
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(String snum,String dept){
        log.info("修改学生院系，snum={},newDept={}",snum,dept);
        Student student = studentMapper.findById(snum);
        if (student==null){
            log.warn("修改失败，学生不存在，snum={}",snum);
            throw new StudentNotFoundException(snum);
        }
        int result = studentMapper.updateDept(snum,dept);
        if (result==0){
            throw new IllegalStateException("修改院系失败，影响行数为0");
        }
        log.info("修改学生院系成功，snum={}",snum);
    }

    public List<StudentResponse> findByDept(String dept){
        log.debug("按院系查询学生，dept={}",dept);
        List<Student> students = studentMapper.findByDept(dept);
        return students.stream().map(StudentResponse::from).toList();
    }

    public List<StudentResponse> searchStudents(String name,String dept){
        log.debug("搜索学生，name={},dept={}",name,dept);
        List<Student> studentList = studentMapper.searchStudents(name, dept);
        return studentList.stream().map(StudentResponse::from).toList();
    }

    @Caching(evict = {
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_INFO,
                    key = "#snum"
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_LIST,
                    allEntries = true
            ),
            @CacheEvict(
                    cacheNames = RedisKeyConstant.STUDENT_STAT,
                    allEntries = true
            )
    })
    @Transactional(rollbackFor = Exception.class)
    public void updateStudentInfo(
            String snum,
            String dept,
            String telephone
    ) {
        log.info("修改学生综合信息，snum={},dept={}",snum,dept);
        int deptRows = studentMapper.updateDept(snum, dept);

        if (deptRows != 1) {
            log.error("修改综合信息失败，修改院系形象行数异常，snum={},rows={}",snum,deptRows);
            throw new IllegalStateException("修改院系失败");
        }

        int telephoneRows = studentMapper.updateTelephone(telephone, snum);

        if (telephoneRows != 1) {
            log.error("修改信息失败，修改电话影响行数异常，snum={},rows={}",snum,telephoneRows);
            throw new IllegalStateException("修改电话失败");
        }
        log.info("修改学生综合信息成功，snum={}",snum);
    }

    public StudentStatisticsResponse getStatistics(){
        log.debug("查询学生统计数据");
        long total = studentMapper.count();
        List<StudentStatisticsResponse.DeptCount> deptCounts = studentMapper.countGroupByDept();
        return new StudentStatisticsResponse(total,deptCounts);
    }

    //新增foreach逐项查询功能
    public List<StudentResponse> findByIds(List<Integer> ids){
        if (ids==null||ids.isEmpty()){
            return List.of();
        }
        log.debug("根据ID集合批量查询，size={}",ids.size());
        List<Student> studentList=studentMapper.findByIds(ids);
        return studentList.stream().map(StudentResponse::from).toList();
    }

    //分页查询
    @Cacheable(
            cacheNames = RedisKeyConstant.STUDENT_LIST,
            key = "'page:' + #page + ':size:' + #size"
    )
    public StudentPageResponse findPage(int page, int size) {
        log.debug("分页查询学生，page={},size={}",page,size);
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
