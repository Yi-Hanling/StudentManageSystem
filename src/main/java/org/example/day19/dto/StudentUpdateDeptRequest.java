package org.example.day19.dto;

import jakarta.validation.constraints.NotBlank;

public class StudentUpdateDeptRequest {
    @NotBlank(message = "院系不能为空")
    private String dept;

    public StudentUpdateDeptRequest(){};

    public String getDept(){
        return dept;
    }

    public void setDept(String dept){
        this.dept=dept;
    }
}
