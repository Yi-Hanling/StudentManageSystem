package org.example.day19.common;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String snum) {
        super("学号为 " + snum + " 的学生不存在");
    }
}
