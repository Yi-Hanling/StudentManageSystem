package org.example.day19.service;

import org.example.day19.common.StudentNotFoundException;
import org.example.day19.dto.StudentCreateRequest;
import org.example.day19.dto.StudentResponse;
import org.example.day19.entity.Student;
import org.example.day19.mapper.StudentMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StudentServiceTest {

    @Mock
    private StudentMapper studentMapper;

    @Mock
    private OperationLogService logService;

    @InjectMocks
    private StudentService studentService;

    // ================== 1. findById 测试 ==================
    @Test
    @DisplayName("findById: 学生存在时，应返回学生对象")
    public void findById_whenExists_shouldReturnStudent() {
        // Arrange
        String snum = "2024001";
        Student mockStudent = new Student();
        mockStudent.setSnum(snum);
        mockStudent.setSname("张三");

        when(studentMapper.findById(snum)).thenReturn(mockStudent);

        // Act
        Student result = studentService.findById(snum);

        // Assert
        assertNotNull(result);
        assertEquals("张三", result.getSname());
        verify(studentMapper, times(1)).findById(snum);
    }

    @Test
    @DisplayName("findById: 学生不存在时，应抛出 StudentNotFoundException")
    public void findById_whenNotExists_shouldThrowException() {
        // Arrange
        String snum = "999999";
        when(studentMapper.findById(snum)).thenReturn(null);

        // Act & Assert
        assertThrows(StudentNotFoundException.class, () -> studentService.findById(snum));
        verify(studentMapper, times(1)).findById(snum);
    }

    // ================== 2. add 测试 ==================
    @Test
    @DisplayName("add: 成功插入应返回 1")
    public void add_whenSuccess_shouldReturn1() {
        StudentCreateRequest request = new StudentCreateRequest();
        request.setSnum("001");
        when(studentMapper.add(request)).thenReturn(1);

        int result = studentService.add(request);

        assertEquals(1, result);
        verify(studentMapper).add(request);
    }

    @Test
    @DisplayName("add: 学号已存在，应返回 0")
    public void add_whenDuplicate_shouldReturn0() {
        StudentCreateRequest request = new StudentCreateRequest();
        request.setSnum("001");
        when(studentMapper.add(request)).thenReturn(0);

        int result = studentService.add(request);

        assertEquals(0, result);
    }

    @Test
    @DisplayName("add: 数据库异常，应返回 -1")
    public void add_whenDatabaseError_shouldReturnMinus1() {
        StudentCreateRequest request = new StudentCreateRequest();
        request.setSnum("001");
        when(studentMapper.add(request)).thenReturn(-1);

        int result = studentService.add(request);

        assertEquals(-1, result);
    }

    // ================== 3. deleteById 测试 ==================
    @Test
    @DisplayName("deleteById: 删除成功时不抛异常")
    public void deleteById_whenSuccess_shouldNotThrow() {
        String snum = "001";
        when(studentMapper.deleteById(snum)).thenReturn(1);

        assertDoesNotThrow(() -> studentService.deleteById(snum));
        verify(studentMapper).deleteById(snum);
    }

    @Test
    @DisplayName("deleteById: 删除失败(不存在)时应抛出异常")
    public void deleteById_whenNotFound_shouldThrowException() {
        String snum = "999";
        when(studentMapper.deleteById(snum)).thenReturn(0);

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteById(snum));
    }

    // ================== 4. updateDept 测试 ==================
    @Test
    @DisplayName("updateDept: 学生不存在时应抛出异常")
    public void updateDept_whenStudentNotExists_shouldThrow() {
        String snum = "999";
        when(studentMapper.findById(snum)).thenReturn(null);

        assertThrows(StudentNotFoundException.class, () -> studentService.updateDept(snum, "计算机系"));
    }

    @Test
    @DisplayName("updateDept: 更新影响行数为0时应抛出异常")
    public void updateDept_whenUpdateFails_shouldThrow() {
        String snum = "001";
        Student mockStudent = new Student();
        when(studentMapper.findById(snum)).thenReturn(mockStudent);
        when(studentMapper.updateDept(snum, "计算机系")).thenReturn(0);

        assertThrows(IllegalStateException.class, () -> studentService.updateDept(snum, "计算机系"));
    }

    @Test
    @DisplayName("updateDept: 更新成功时不应抛出异常")
    public void updateDept_whenSuccess_shouldNotThrow() {
        String snum = "001";
        Student mockStudent = new Student();
        when(studentMapper.findById(snum)).thenReturn(mockStudent);
        when(studentMapper.updateDept(snum, "计算机系")).thenReturn(1);

        assertDoesNotThrow(() -> studentService.updateDept(snum, "计算机系"));
    }

    // ================== 5. updateStudentInfo 测试（重点：验证交互） ==================
    @Test
    @DisplayName("updateStudentInfo: 院系更新失败时，不应继续更新电话")
    public void updateStudentInfo_whenDeptFails_shouldNotUpdatePhone() {
        String snum = "001";
        // 打桩：院系修改影响行数为 0
        when(studentMapper.updateDept(snum, "新院系")).thenReturn(0);

        // 断言抛出异常
        assertThrows(IllegalStateException.class,
                () -> studentService.updateStudentInfo(snum, "新院系", "13800000000"));

        // 核心验证：绝不能调用更新电话的方法
        verify(studentMapper, never()).updateTelephone(anyString(), anyString());
    }

    @Test
    @DisplayName("updateStudentInfo: 电话更新失败时应抛出异常")
    public void updateStudentInfo_whenPhoneFails_shouldThrow() {
        String snum = "001";
        when(studentMapper.updateDept(snum, "新院系")).thenReturn(1);
        when(studentMapper.updateTelephone("13800000000", snum)).thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> studentService.updateStudentInfo(snum, "新院系", "13800000000"));
    }

    // ================== 6. findByIds 测试 ==================
    @Test
    @DisplayName("findByIds: 传入空列表时，应直接返回空列表且不查数据库")
    public void findByIds_whenIdsEmpty_shouldReturnEmptyAndNotCallDb() {
        // Act
        List<StudentResponse> result = studentService.findByIds(List.of());

        // Assert
        assertTrue(result.isEmpty());
        // 核心验证：根本没去连数据库
        verify(studentMapper, never()).findByIds(any());
    }
}