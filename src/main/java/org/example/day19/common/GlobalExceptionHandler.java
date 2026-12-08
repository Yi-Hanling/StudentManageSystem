package org.example.day19.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 声明 Logger（必须是 slf4j 的 Logger）
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(m -> m != null && !m.isBlank())
                .collect(Collectors.joining(","));

        // 2. 参数校验失败是客户端问题，用 warn 级别
        log.warn("参数校验失败: {}", message);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.error(400, message.isEmpty() ? "参数校验失败" : message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        // 3. 删掉 e.printStackTrace()，改成 log.error
        // 注意：最后一个参数传 e，SLF4J 会自动打印完整堆栈
        log.error("服务器发生未知异常", e);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "服务器内部错误"));
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<?> handleStudentNotFound(StudentNotFoundException e) {
        // 4. 业务异常也是预期内的，用 warn 级别
        log.warn("业务异常-学生不存在: {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Result.error(404, e.getMessage()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstrainViolation(ConstraintViolationException e){
        String message =e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage).collect(Collectors.joining(","));
        log.warn("参数校验失败：{}",message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.error(400,message));
    }
}