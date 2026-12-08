package org.example.day19.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.example.day19.common.Result;
import org.example.day19.dto.*;
import org.example.day19.entity.Student;
import org.example.day19.service.StudentService;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/students")
@Validated
public class StudentController {

    private static final Logger log= LoggerFactory.getLogger(StudentController.class);

    // 注入 StudentService
    private final StudentService studentService;

    public StudentController(StudentService studentService){
        this.studentService=studentService;
    }

    @GetMapping
    public ResponseEntity<Result<List<StudentResponse>>> getStudents(){
        List<Student> students=studentService.findAll();
        List<StudentResponse> responses=students.stream()
                .map(StudentResponse::from).toList();
        return ResponseEntity.ok(Result.success(responses));
    }



    @PostMapping
    public ResponseEntity<Result<Void>> addStudent(@Valid @RequestBody StudentCreateRequest request){
        log.info("新增学生请求，snum={},name={}",request.getSnum(),request.getSname());
        int result=studentService.add(request);
        if (result==1){
            log.info("新增学生成功，snum={}",request.getSnum());
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success(null));
        }
        else if (result==0){
            log.warn("新增学生失败，学号已存在，snum={}",request.getSnum());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Result.error(409,"学号已存在，不能重复添加"));
        }
        else {
            log.error("新增学生失败，数据库异常，snum={}",request.getSnum());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error(500,"数据库异常，添加失败"));
        }
    }


    @GetMapping("/page")
    public ResponseEntity<Result<StudentPageResponse>> findPage(
            @RequestParam(defaultValue = "1") @Min(value = 1,message = "页码必须大于0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1,message = "每页条数必须大于0") int size
    ) {

        if (size > 100) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "每页最多查询100条"));
        }

        StudentPageResponse pageResp = studentService.findPage(page, size);
        return ResponseEntity.ok(Result.success(pageResp));
    }
    @GetMapping("/searchDept")
    public ResponseEntity<Result<List<StudentResponse>>> findByDept(@RequestParam @NotBlank(message = "院系不能为空") String dept){
        List<StudentResponse> responseList=studentService.findByDept(dept);
        return ResponseEntity.ok(Result.success(responseList));
    }
    @GetMapping("/search")
    public ResponseEntity<Result<List<StudentResponse>>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String dept
    ){
        List<StudentResponse> responseList=studentService.searchStudents(name,dept);
        return ResponseEntity.ok(Result.success(responseList));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Result<StudentStatisticsResponse>> getStatistics(){
        StudentStatisticsResponse response=studentService.getStatistics();
        return ResponseEntity.ok(Result.success(response));
    }
    @GetMapping("/{snum}")
    public ResponseEntity<Result<StudentResponse>> getStudent(@PathVariable String snum) {
        log.info("查询学生详情,snum={}",snum);
        Student student = studentService.findById(snum);
        StudentResponse response=StudentResponse.from(student);

        return ResponseEntity.ok(Result.success(response));
    }
    @DeleteMapping("/{snum}")
    public ResponseEntity<Result<Void>> deleteStudent(@PathVariable String snum){
        log.info("删除学生请求,snum={}",snum);
        studentService.deleteById(snum);
        return ResponseEntity.ok(Result.success(null));
    }
    @PatchMapping("/{snum}")
    public ResponseEntity<Result<Void>> updateDept(@PathVariable String snum, @Valid @RequestBody StudentUpdateDeptRequest request){
        String newDept=request.getDept();
        log.info("修改学生院系请求，snum={},newDept={}",snum,newDept);
        studentService.updateDept(snum,newDept);
        return ResponseEntity.ok(Result.success(null));
    }

    @GetMapping("/findByIds")
    public ResponseEntity<Result<List<StudentResponse>>> findByIds(
            @RequestParam List<Integer> ids
    ){
        List<StudentResponse> responseList=studentService.findByIds(ids);
        return ResponseEntity.ok(Result.success(responseList));
    }
}