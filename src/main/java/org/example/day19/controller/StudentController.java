package org.example.day19.controller;

import jakarta.validation.Valid;
import jdk.management.jfr.RemoteRecordingStream;
import org.example.day19.common.Result;
import org.example.day19.dto.*;
import org.example.day19.entity.Student;
import org.example.day19.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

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
        int result=studentService.add(request);
        if (result==1){
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success(null));
        }
        else if (result==0){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Result.error(409,"学号已存在，不能重复添加"));
        }
        else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error(500,"数据库异常，添加失败"));
        }
    }


    @GetMapping("/page")
    public ResponseEntity<Result<StudentPageResponse>> findPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        if (page < 1 || size < 1 || size > 100) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "分页参数不合法"));
        }

        StudentPageResponse pageResp = studentService.findPage(page, size);
        return ResponseEntity.ok(Result.success(pageResp));
    }
    @GetMapping("/searchDept")
    public ResponseEntity<Result<List<StudentResponse>>> findByDept(@RequestParam String dept){
        if (dept==null||dept.trim().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.error(400,"院系不能为空"));
        }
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
        Student student = studentService.findById(snum);
        if (student==null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.error(404, "未找到该学生"));
        }
        StudentResponse response=StudentResponse.from(student);

        return ResponseEntity.ok(Result.success(response));
    }
    @DeleteMapping("{snum}")
    public ResponseEntity<Result<Void>> deleteStudent(@PathVariable String snum){
        if (snum==null||snum.trim().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.error(400,"学号不能为空"));
        }
        int result=studentService.deleteById(snum);
        if (result==0){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error(404,"未找到学号"));
        }
        else if (result>0){
            return ResponseEntity.ok(Result.success(null));
        }
        else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error(500,"数据库异常"));
        }
    }
    @PatchMapping("{snum}")
    public ResponseEntity<Result<Void>> updateDept(@PathVariable String snum, @Valid @RequestBody StudentUpdateDeptRequest request){
        String newDept=request.getDept();
        int result=studentService.updateDept(snum,newDept);
        if (result==1){
            return ResponseEntity.ok(Result.success(null));
        }
        else if (result==0){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error(404,"未找到学号"));
        }else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error(500,"数据库异常"));
        }
    }

    @GetMapping("/findByIds")
    public ResponseEntity<Result<List<StudentResponse>>> findByIds(
            @RequestParam List<Integer> ids
    ){
        List<StudentResponse> responseList=studentService.findByIds(ids);
        return ResponseEntity.ok(Result.success(responseList));
    }
}